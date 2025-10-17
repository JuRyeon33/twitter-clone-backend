package com.julyun.TwitterClone.repository;

import com.julyun.TwitterClone.entity.Like;
import com.julyun.TwitterClone.entity.Post;
import com.julyun.TwitterClone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserAndPost(User user, Post post);
    boolean existsByUserAndPost(User user, Post post);
}
