package edu.sbs.cs;

//功能开发任务
public class FeatureTask extends TaskItem{
    //子类专属属性：开发模块（如“登录模块”）
    private String module;
    //构造方法
    public FeatureTask(String title, String description, String priority, String module) {
        super(title, description, priority,"待办",0.0);//默认状态“待办”，进度0%
        this.module = module;
    }
    //实现父类的抽象方法，展示功能开发任务的详情
    public void displayDetails()
    {
        System.out.println("=== 功能开发任务 ===");
        System.out.println("标题：" + getTitle());
        System.out.println("描述：" + getDescription());
        System.out.println("优先级：" + getPriority());
        System.out.println("开发模块：" + module);
        System.out.println("状态：" + getStatus());
        System.out.println("进度：" + (getProgress() * 100) + "%");
    }
}
