delete from `authority`
where user_id = (select id from `user` where username = :username)
