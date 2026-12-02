package com.sneakylink.repository;

import com.sneakylink.model.FeedbackPost;
import com.sneakylink.model.FeedbackType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackPostRepository extends JpaRepository<FeedbackPost, Long> {
    List<FeedbackPost> findAllByOrderByCreatedAtDesc();
    List<FeedbackPost> findByFeedbackTypeOrderByCreatedAtDesc(FeedbackType feedbackType);
}
