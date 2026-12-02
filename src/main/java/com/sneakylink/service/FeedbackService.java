package com.sneakylink.service;

import com.sneakylink.dto.FeedbackCreateRequest;
import com.sneakylink.dto.FeedbackReplyRequest;
import com.sneakylink.model.*;
import com.sneakylink.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackPostRepository feedbackPostRepository;
    private final ShoeRepository shoeRepository;

    public FeedbackService(FeedbackPostRepository feedbackPostRepository, ShoeRepository shoeRepository) {
        this.feedbackPostRepository = feedbackPostRepository;
        this.shoeRepository = shoeRepository;
    }

    public List<FeedbackPost> listPosts(String typeFilter) {
        if (typeFilter == null || typeFilter.isBlank() || "ALL".equalsIgnoreCase(typeFilter)) {
            return feedbackPostRepository.findAllByOrderByCreatedAtDesc();
        }
        FeedbackType parsed = FeedbackType.valueOf(typeFilter.trim().toUpperCase());
        return feedbackPostRepository.findByFeedbackTypeOrderByCreatedAtDesc(parsed);
    }

    @Transactional
    public FeedbackPost createPost(FeedbackCreateRequest req) {
        FeedbackPost post = new FeedbackPost();
        post.setAuthorName(req.authorName().trim());
        post.setFeedbackType(req.feedbackType());
        post.setRating(req.rating());
        post.setTitle(req.title().trim());
        post.setMessage(req.message().trim());

        if (req.shoeId() != null) {
            Shoe shoe = shoeRepository.findById(req.shoeId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Referenced shoe not found"));
            post.setShoe(shoe);
        }
        return feedbackPostRepository.save(post);
    }

    @Transactional
    public FeedbackPost addManagerReply(Long id, FeedbackReplyRequest req) {
        FeedbackPost post = feedbackPostRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Feedback post not found"));
        post.setManagerReply(req.managerReply().trim());
        return feedbackPostRepository.save(post);
    }

    @Bean
    CommandLineRunner seedFeedbackPosts() {
        return args -> {
            if (feedbackPostRepository.count() > 0) {
                return;
            }
            FeedbackPost p1 = new FeedbackPost();
            p1.setAuthorName("Tariq M.");
            p1.setFeedbackType(FeedbackType.COMPLIMENT);
            p1.setRating(5);
            p1.setTitle("Cobalt Pulse 1 craftsmanship & fast pickup");
            p1.setMessage("Picked up my Cobalt Pulse 1 pair from the Flagship Vault window. The leather stitching and electric blue accents look even sharper in person.");
            p1.setManagerReply("Appreciate the love, Tariq! Glad the morning vault pickup ran smoothly.");
            shoeRepository.findBySkuIgnoreCase("SL-1001").ifPresent(p1::setShoe);

            FeedbackPost p2 = new FeedbackPost();
            p2.setAuthorName("Nadia K.");
            p2.setFeedbackType(FeedbackType.REVIEW);
            p2.setRating(4);
            p2.setTitle("True to size on Midnight Volt Runner 97");
            p2.setMessage("Great lockdown and breathable mesh on long runs. Went half a size up for thicker running socks and it fits spot-on.");
            shoeRepository.findBySkuIgnoreCase("SL-1002").ifPresent(p2::setShoe);

            FeedbackPost p3 = new FeedbackPost();
            p3.setAuthorName("Devon R.");
            p3.setFeedbackType(FeedbackType.COMPLAINT);
            p3.setRating(2);
            p3.setTitle("Outer shipping box had a crushed corner");
            p3.setMessage("The sneakers inside were unharmed, but the outer shipping carton took a hit in transit. Please add corner protectors on express parcels.");
            p3.setManagerReply("Thanks for flagging this, Devon. We have added reinforced corner guards to all courier boxes.");
            shoeRepository.findBySkuIgnoreCase("SL-1004").ifPresent(p3::setShoe);

            feedbackPostRepository.saveAll(List.of(p1, p2, p3));
        };
    }
}
