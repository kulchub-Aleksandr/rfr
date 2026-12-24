delete from `photo_like` where photo_id in (select id from `photo` where user_id = :id)
