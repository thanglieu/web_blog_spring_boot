package com.example.web.form;

import java.util.ArrayList;
import java.util.List;

// [GIỮ] Như ArticleForm của bản modular, chỉ đổi package.
public class ArticleForm {
    private String title;
    private String content;
    private List<Long> topics = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<Long> getTopics() { return topics; }
    public void setTopics(List<Long> topics) { this.topics = topics; }
}
