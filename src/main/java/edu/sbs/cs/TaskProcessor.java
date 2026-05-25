package edu.sbs.cs;
import java.util.List;

// 泛型类：处理继承自TaskItem的任务类型
public class TaskProcessor<T extends TaskItem>{
    private List<T> tasks;

    public TaskProcessor(List<T> tasks) {
        this.tasks = tasks;
    }

    //统计已完成任务数量
    public int countCompletedTasks() {
        return (int) tasks.stream()
                .filter(task -> "已完成".equals(task.getStatus()))
                .count();
    }

    //计算平均进度
    public double calculateAverageProgress() {
        if (tasks.isEmpty()) return 0.0;
        double total = tasks.stream()
                .mapToDouble(TaskItem::getProgress)
                .sum();
        return total / tasks.size();
    }

    //展示所有任务详情（多态调用）
    public void displayAllTasks() {
        for (T task : tasks) {
            task.displayDetails(); // 调用子类重写的方法
            System.out.println("---");
        }
    }
}
