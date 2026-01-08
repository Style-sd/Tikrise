package com.sdyle.tikrise.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sdyle.tikrise.model.dto.mockinterview.MockInterviewAddRequest;
import com.sdyle.tikrise.model.dto.mockinterview.MockInterviewEventRequest;
import com.sdyle.tikrise.model.dto.mockinterview.MockInterviewQueryRequest;
import com.sdyle.tikrise.model.entity.MockInterview;
import com.sdyle.tikrise.model.entity.User;

/**
* @author Sdyle
* @description 针对表【mock_interview(模拟面试)】的数据库操作Service
* @createDate 2026-01-04 14:56:27
*/
public interface MockInterviewService extends IService<MockInterview> {

    //创建模拟面试
    Long createMockInterview(MockInterviewAddRequest mockInterviewAddRequest, User user);


    QueryWrapper<MockInterview> getQueryWrapper(MockInterviewQueryRequest mockInterviewQueryRequest);

    String handleMockInterviewEvent(MockInterviewEventRequest mockInterviewEventRequest, User loginUser);
}
