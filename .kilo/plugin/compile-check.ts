import type { Plugin } from "@kilocode/plugin"
import { existsSync } from "node:fs"
import { dirname, isAbsolute, join, relative, resolve, sep } from "node:path"

const isWindows = process.platform === "win32"

const findModule = (root: string, start: string): string | undefined => {
  let current = start
  while (current && current !== root) {
    if (existsSync(join(current, "build.gradle")) || existsSync(join(current, "build.gradle.kts"))) {
      return current
    }
    const parent = dirname(current)
    if (parent === current) return undefined
    current = parent
  }
  return undefined
}

const isInside = (base: string, file: string): boolean => {
  const rel = relative(base, file)
  return rel !== "" && !rel.startsWith("..") && !isAbsolute(rel)
}

const server: Plugin = async ({ directory, worktree, $ }) => {
  const root = worktree || directory
  const clientDir = join(root, "rfr-gql-client")

  return {
    "tool.execute.after": async (input, output) => {
      if (!["edit", "write", "patch"].includes(input.tool)) return
      const args = input.args ?? {}
      const file = args.filePath ?? args.file_path ?? args.path
      if (typeof file !== "string" || !file) return
      const abs = isAbsolute(file) ? resolve(file) : resolve(root, file)
      try {
        if (abs.endsWith(".java")) {
          const moduleDir = findModule(root, dirname(abs))
          if (!moduleDir) return
          const module = relative(root, moduleDir).split(sep).join(":")
          const isTest = abs.split(sep).join("/").includes("/src/test/")
          const task = `:${module}:${isTest ? "compileTestJava" : "compileJava"}`
          const result = isWindows
            ? await $`cmd.exe /c gradlew.bat ${task} --console=plain`.cwd(root).nothrow().quiet()
            : await $`./gradlew ${task} --console=plain`.cwd(root).nothrow().quiet()
          const status = result.exitCode === 0 ? "OK" : "FAILED"
          const text = `${result.stdout}${result.stderr}`.trim()
          output.output += `\n[compile-check] ${task}: ${status}`
          if (text) output.output += `\n${text}`
        } else if ((abs.endsWith(".ts") || abs.endsWith(".tsx")) && isInside(clientDir, abs)) {
          const result = isWindows
            ? await $`cmd.exe /c npx tsc --noEmit`.cwd(clientDir).nothrow().quiet()
            : await $`npx tsc --noEmit`.cwd(clientDir).nothrow().quiet()
          const status = result.exitCode === 0 ? "OK" : "FAILED"
          const text = `${result.stdout}${result.stderr}`.trim()
          output.output += `\n[compile-check] npx tsc --noEmit: ${status}`
          if (text) output.output += `\n${text}`
        }
      } catch (error) {
        output.output += `\n[compile-check] error: ${String(error)}`
      }
    },
  }
}

export default { id: "compile-check", server }
