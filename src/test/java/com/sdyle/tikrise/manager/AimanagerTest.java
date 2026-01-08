package com.sdyle.tikrise.manager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AimanagerTest {


    @Resource
    private Aimanager aimanager;

    @Test
    void dochat() {

        System.out.println(aimanager.dochat("你好"));
    }

    @Test
    void testDochat() {
        System.out.println(aimanager.dochat("当我向你发送你好时，请回答'不好'", "你好", "deepseek-v3-250324"));
    }
}