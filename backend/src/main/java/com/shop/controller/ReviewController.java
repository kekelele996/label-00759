package com.shop.controller;

import com.shop.common.Result;
import com.shop.entity.Review;
import com.shop.service.ReviewService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/review")
public class ReviewController {
    private final ReviewService reviewService;
    
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    
    @GetMapping("/product/{productId}")
    public Result<List<Review>> listByProduct(@PathVariable Long productId) {
        return Result.success(reviewService.listByProduct(productId));
    }
    
    @PostMapping
    public Result<Void> add(@RequestBody Review review) {
        if (reviewService.add(review)) {
            return Result.success();
        }
        return Result.error("评价失败");
    }
}
