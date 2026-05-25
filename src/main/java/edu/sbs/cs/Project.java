package edu.sbs.cs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class Project {
    private String projectName;
    private String projectDescription;
    private String deadline;

    //核心嵌套集合：存储项目内「成员-任务列表」的映射（项目描述明确要求）
    private Map<TeamMember, List<TaskItem>> memberTaskMap;

    //构造方法
    public Project(String projectName, String projectDescription, String deadline, Map<TeamMember, List<TaskItem>> memberTaskMap) {
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.deadline = deadline;
        this.memberTaskMap = (memberTaskMap != null) ? memberTaskMap : new HashMap<>();//初始化嵌套集合
    }

    public Project(String projectName, String projectDescription, String deadline) {
        this.projectName = projectName;
        this.projectDescription = projectDescription;
        this.deadline = deadline;
        this.memberTaskMap = new HashMap<>();
    }

    // 给项目添加成员（初始无任务）
    public void addMember(TeamMember member) {
        // 避免重复添加：如果成员不存在，就添加并初始化空任务列表
        memberTaskMap.putIfAbsent(member, new ArrayList<>());
    }

    //移除项目成员（包含其任务）
    public boolean removeMember(TeamMember member) {
        if (memberTaskMap.containsKey(member)) {
            memberTaskMap.remove(member); //移除成员及其所有任务
            return true;
        }
        return false; //成员不在项目中，移除失败
    }

    //getter
    public String getProjectName() {
        return projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public String getDeadline() {
        return deadline;
    }

    public Map<TeamMember, List<TaskItem>> getMemberTaskMap() {
        return memberTaskMap;
    }

    //给成员分配任务
    public void assignTask(TeamMember member, TaskItem task) {
        List<TaskItem> tasks = memberTaskMap.get(member);
        if (tasks != null) {
            tasks.add(task);
        }else  {
            System.out.println("该成员不在项目中，无法分配任务");
        }
    }
}
