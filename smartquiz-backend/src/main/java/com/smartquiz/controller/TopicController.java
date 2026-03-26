package com.smartquiz.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/topics")
public class TopicController {

    @GetMapping("/top")
    public List<String> getTopTopics() {

        // TEMP dummy data (later connect DB)
        List<String> topics = new ArrayList<>();
        topics.add("Operating System");
        topics.add("DBMS");
        topics.add("Data Structures");

        return topics;
    }
}