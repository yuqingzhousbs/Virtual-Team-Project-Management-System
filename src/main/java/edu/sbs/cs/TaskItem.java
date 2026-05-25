package edu.sbs.cs;

import java.util.Arrays;

//抽象基类
public abstract class TaskItem {
    private String title;
    private String description;
    private String priority;
    private String status;
    private double progress;

    //构造方法
    public TaskItem(String title, String description, String priority, String status, double progress) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.progress = progress;
    }

    //只读属性title,description,priority
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }
    //可修改属性status,progress
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!Arrays.asList("待办", "进行中", "已完成").contains(status)) {
            throw new IllegalArgumentException("状态必须是：待办/进行中/已完成");
        }
        this.status = status;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
        if (progress < 0 || progress > 1) {
            throw new IllegalArgumentException("进度必须在0.0~1.0之间");
        }
        this.progress = progress;
    }

    //抽象方法：子类按自身类型输出特定的信息
    public abstract void displayDetails();
}
