package edu.sbs.cs;

//缺陷报告
public class BugReport extends TaskItem{
    //子类专属属性：严重程度（高/中/低）
    private String severity;
    public BugReport(String title, String description, String priority, String severity){
        super(title, description, priority,"待办",0.0);//默认状态“待办”，进度0%
        this.severity = severity;
    }
    //重写父类抽象方法（多态）
    public void  displayDetails()
    {
        System.out.println("=== 缺陷修复任务 ===");
        System.out.println("标题：" + getTitle());
        System.out.println("描述：" + getDescription());
        System.out.println("优先级：" + getPriority());
        System.out.println("严重程度：" + severity);
        System.out.println("状态：" + getStatus());
        System.out.println("进度：" + (getProgress() * 100) + "%");

    }
}
