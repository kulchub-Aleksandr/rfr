delete from `photo_like` where like_id in (select id from `like` where user_id = :id)
