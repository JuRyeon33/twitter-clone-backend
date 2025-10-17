package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.dto.PostRequest;
import com.julyun.TwitterClone.dto.PostResponse;
import com.julyun.TwitterClone.entity.Post;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.exception.ResourceNotFoundException;
import com.julyun.TwitterClone.exception.UnauthorizedException;
import com.julyun.TwitterClone.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    private final PostRepository postRepository;

    // 사용자 이름 대신 User 객체를 직접 받습니다.
    public PostResponse createPost(PostRequest request, User author) {
        Post post = new Post();
        post.setContent(request.getContent());
        // DB 조회 없이 바로 작성자를 설정합니다.
        post.setAuthor(author);
        postRepository.save(post); // save 메서드는 post 객체에 ID를 채워줍니다.

        // savedPost 대신 ID가 채워진 원본 post 객체를 사용해 응답을 생성합니다.
        // 이렇게 하면 지연 로딩 문제를 피하고 완전한 author 정보를 보장할 수 있습니다.
        return PostResponse.from(post);
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getPosts(Pageable pageable) {
        return postRepository.findAllWithAuthor(pageable)
                .map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long postId) {
        Post post = postRepository.findByIdWithAuthorAndLikes(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다: " + postId));
        return PostResponse.from(post);
    }

    // 삭제 시에도 User 객체를 받도록 수정합니다.
    public void deletePost(Long postId, User currentUser) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다: " + postId));

        // 권한 확인
        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("게시물을 삭제할 권한이 없습니다");
        }
        postRepository.delete(post);
    }
}

