package com.myhouse.server.service;

import cn.dev33.satoken.util.SaResult;
import com.myhouse.server.entity.PondFeedback;
import com.myhouse.server.entity.PondFeedbackReply;
import com.myhouse.server.entity.PondTag;

import java.util.List;

public interface PondFeedbackService {
    SaResult submitFeedback(PondFeedback feedback, String ip, String userAgent);
    SaResult listFeedback(int page, int pageSize, String category);
    SaResult likeFeedback(Long id, String ip, String userAgent);
    SaResult getFeedbackDetail(Long id);

    // Admin APIs
    SaResult adminListFeedback(int page, int pageSize, String status, String category);
    SaResult approveFeedback(Long id);
    SaResult rejectFeedback(Long id);
    SaResult adoptFeedback(Long id, String adoptedNote);
    SaResult resetToPending(Long id);
    SaResult completeFeedback(Long id);
    SaResult adminReplyFeedback(Long id, String content, String ip, String userAgent);
    SaResult togglePinFeedback(Long id);
    SaResult toggleFeatureFeedback(Long id);
    SaResult deleteFeedback(Long id);

    SaResult listAllTags();
    SaResult bindFeedbackTags(Long id, List<Long> tagIds);
    SaResult addPondTag(PondTag tag);
    SaResult updatePondTag(Long id, PondTag tag);
    SaResult deletePondTag(Long id);
}
