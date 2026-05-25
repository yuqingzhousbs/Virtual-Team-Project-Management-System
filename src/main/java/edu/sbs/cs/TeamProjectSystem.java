package edu.sbs.cs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TeamProjectSystem {
    private static List<TeamMember> allMembers = new ArrayList<>();
    private static Map<String,Project> allProjects = new HashMap<>();//存储所有项目（项目描述要求）
    private static TeamMember currentMember=null;//当前登录用户（初始为null）

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        //主菜单选项
        while(true){
            System.out.println("———虚拟团队项目管理系统———");
            //未登录，只显示注册、登录、退出
            if (currentMember==null){
                System.out.println("1. 注册成员");
                System.out.println("2. 成员登录");
                System.out.println("7. 退出系统");
            }else {
                System.out.println("3. 查看分配的任务（User）");
                System.out.println("4. 按项目/状态筛选查询任务");
                if (currentMember.getRole().equals(TeamMember.role_admin)){
                    System.out.println("5. 管理员菜单（仅项目经理）");
                }
                System.out.println("6. 退出登录");
                System.out.println("7. 退出系统");
            }
            System.out.println("请选择操作：（输入数字）");
            int choice;
            //处理输入非数字的异常
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("输入错误，请输入数字！");
                sc.nextLine();
                continue;
            }

            //未登录状态的处理（只处理1/2/7选项）
            if (currentMember==null){
                switch (choice){
                    case 1:
                        register(sc);
                        break;
                    case 2:
                        login(sc);
                        break;
                    case 7:
                        System.out.println("系统已退出");
                        sc.close();
                        return;
                    default:
                        System.out.println("输入错误，请重新选择");
                }
            }else  {
                //登录后状态的逻辑（处理3/4/5/6/7）
                switch (choice) {
                    case 3:
                        ViewAssignedTasks();
                        break;
                    case 4:
                        SearchTasks(sc);
                        break;
                    case 5:
                        if (currentMember.getRole().equals(TeamMember.role_admin)) {
                            AdminMenu(sc);
                        } else {
                            System.out.println("无权限访问管理员菜单");
                        }
                        break;
                    case 6:
                        currentMember = null;
                        System.out.println("已退出登录");
                        break;
                    case 7:
                        System.out.println("系统已退出");
                        sc.close();
                        return;
                    default:
                        System.out.println("输入错误，请重新选择");
                }
            }
        }
    }
    //注册
    public static void register(Scanner sc){
        System.out.println("请输入id：");
        String id = sc.nextLine();
        System.out.println("请输入姓名：");
        String name = sc.nextLine();
        System.out.println("请输入密码：");
        String password = sc.nextLine();
        System.out.println("请输入角色（User/Admin）：");
        String role = sc.nextLine();

        //输入id后，先判断是否重复
        for(TeamMember teamMember : allMembers){
            if(teamMember.getId().equals(id)){
                System.out.println("注册失败：该id已被使用，请更换");
                return;//直接结束注册
            }
        }

        try{
            TeamMember member = new TeamMember(id, name, password, role);
            allMembers.add(member);
            System.out.println("注册成功！当前成员数量："+allMembers.size());
        } catch (IllegalArgumentException e) {
            System.out.println("注册失败："+e.getMessage());
        }
    }
    //登录
    public static void login(Scanner sc){
        System.out.println("请输入id：");
        String loginId  = sc.nextLine();
        System.out.println("请输入密码：");
        String loginPwd = sc.nextLine();
        //遍历集合查找匹配的成员
        for(TeamMember member : allMembers){
            if(member.getId().equals(loginId) && member.getPassword().equals(loginPwd)){
                System.out.println("登陆成功！欢迎 "+member.getRole()+" 用户："+member.getName());
                currentMember=member;//赋值当前登录用户
                return;
            }
        }
        //遍历完没找到打印提示
        System.out.println("登录失败!id或密码错误");
    }

    public static void ViewAssignedTasks(){
        //存储当前用户的所有任务
        List<TaskItem> userTasks = new ArrayList<>();
        //遍历所有项目，查找当前用户的任务（嵌套集合遍历）
        for (Project project : allProjects.values()) {
            // 获取项目内的“成员-任务”映射
            Map<TeamMember, List<TaskItem>> memberTaskMap = project.getMemberTaskMap();
            // 如果当前用户在该项目中，添加其任务到列表
            if (memberTaskMap.containsKey(currentMember)) {
                userTasks.addAll(memberTaskMap.get(currentMember));
            }
        }
        // 处理无任务场景
        if (userTasks.isEmpty()) {
            System.out.println("暂无分配给你的任务");
            return;
        }
        // 展示任务详情（多态：自动区分FeatureTask/BugReport）
        // 用TaskProcessor处理任务
        TaskProcessor<TaskItem> taskProcessor = new TaskProcessor<>(userTasks);
        System.out.println("==你被分配的任务（共" + userTasks.size() + "个）==");
        //1. 复用 displayAllTasks() 展示任务详情
        taskProcessor.displayAllTasks();
        //2. 调用统计方法，添加任务完成情况统计
        int completedCount = taskProcessor.countCompletedTasks();
        double avgProgress = taskProcessor.calculateAverageProgress();
        System.out.println("==任务统计==");
        System.out.println("已完成任务：" + completedCount + "个");
        System.out.println("平均进度：" + String.format("%.1f", avgProgress * 100) + "%");
        //添加更新任务状态/进度的入口
        updateTaskProgress(userTasks);
    }

    //更新任务的状态和进度（用户操作自己的任务）
    private static void updateTaskProgress(List<TaskItem> userTasks) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n是否需要更新任务状态/进度？（1.是 2.否）");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice != 1) {
            return;
        }
        //选择要更新的任务
        System.out.println("请输入要更新的任务序号（如1）：");
        int taskIndex = sc.nextInt() - 1; // 转换为List索引
        sc.nextLine();
        if (taskIndex < 0 || taskIndex >= userTasks.size()) {
            System.out.println("任务序号错误");
            return;
        }
        TaskItem targetTask = userTasks.get(taskIndex);
        //更新状态
        System.out.println("当前任务状态：" + targetTask.getStatus());
        System.out.println("请输入新状态（待办/进行中/已完成）：");
        String newStatus = sc.nextLine();
        targetTask.setStatus(newStatus);
        //更新进度（限制0~100%）
        System.out.println("当前任务进度：" + (targetTask.getProgress() * 100) + "%");
        System.out.println("请输入新进度（0~100的数字）：");
        double newProgress = sc.nextDouble() / 100; // 转换为0~1的小数
        targetTask.setProgress(newProgress);

        System.out.println("\n任务更新成功！更新后详情：");
        targetTask.displayDetails();
    }
    public static void SearchTasks(Scanner sc){
        //1. 让用户选择筛选条件
        System.out.println("请选择筛选条件：");
        System.out.println("1. 按项目筛选  2. 按任务状态筛选  3. 按任务优先级筛选  4. 按成员筛选");
        int condition = sc.nextInt();
        sc.nextLine();
        //2. 存储筛选结果
        List<TaskItem> resultTasks = new ArrayList<>();
        //3. 根据选择的条件执行筛选
        switch (condition) {
            case 1: //按项目筛选
                System.out.println("请输入要筛选的项目名称：");
                String projectName = sc.nextLine();
                Project targetProject = allProjects.get(projectName);
                if (targetProject != null) {
                    //遍历该项目下所有成员的任务
                    for (List<TaskItem> tasks : targetProject.getMemberTaskMap().values()) {
                        resultTasks.addAll(tasks);
                    }
                }
                break;
            case 2: //按任务状态筛选（待办/进行中/已完成）
                System.out.println("请输入要筛选的任务状态（待办/进行中/已完成）：");
                String targetStatus = sc.nextLine();
                for (Project project : allProjects.values()) {
                    for (List<TaskItem> tasks : project.getMemberTaskMap().values()) {
                        for (TaskItem task : tasks) {
                            if (task.getStatus().equals(targetStatus)) {
                                resultTasks.add(task);
                            }
                        }
                    }
                }
                break;
            case 3: //按任务优先级筛选
                System.out.println("请输入要筛选的任务优先级（如：高/中/低）：");
                String priority = sc.nextLine();
                for (Project project : allProjects.values()) {
                    for (List<TaskItem> tasks : project.getMemberTaskMap().values()) {
                        for (TaskItem task : tasks) {
                            if (task.getPriority().equals(priority)) {
                                resultTasks.add(task);
                            }
                        }
                    }
                }
                break;
            case 4: //按成员筛选（输入成员ID）
                System.out.println("请输入要筛选的成员ID：");
                String memberId = sc.nextLine();
                //先找到对应的成员
                TeamMember targetMember = null;
                for (TeamMember m : allMembers) {
                    if (m.getId().equals(memberId)) {
                        targetMember = m;
                        break;
                    }
                }
                if (targetMember == null) {
                    System.out.println("成员不存在");
                    return;
                }
                //遍历所有项目，收集该成员的任务
                for (Project project : allProjects.values()) {
                    Map<TeamMember, List<TaskItem>> memberTasks = project.getMemberTaskMap();
                    if (memberTasks.containsKey(targetMember)) {
                        resultTasks.addAll(memberTasks.get(targetMember));
                    }
                }
                break;

            default:
                System.out.println("筛选条件选择错误");
                return;
        }
        //4. 展示筛选结果
        if (resultTasks.isEmpty()) {
            System.out.println("未找到符合条件的任务");
            return;
        }
        System.out.println("== 找到" + resultTasks.size() + "个符合条件的任务 ==");
        TaskProcessor<TaskItem> processor = new TaskProcessor<>(resultTasks);
        processor.displayAllTasks();
    }

    //管理员专属菜单（仅Admin可进入）
    public static void AdminMenu(Scanner sc){
        while (true) {
            System.out.println("==管理员菜单==");
            System.out.println("1. 创建新项目");
            System.out.println("2. 给项目添加成员");
            System.out.println("3. 创建并分配任务");
            System.out.println("4. 查看所有项目及状态");
            System.out.println("5. 删除项目");
            System.out.println("6. 移除项目成员");
            System.out.println("7. 生成进度报告（高级）");
            System.out.println("8. 返回主菜单");
            System.out.print("请选择操作（输入数字）：");

            //接收用户选择（处理输入格式错误）
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim()); // trim()避免空格干扰
            } catch (NumberFormatException e) {
                System.out.println("输入错误，请输入数字");
                continue; //重新显示菜单
            }

            //根据选择调用对应功能
            switch (choice) {
                case 1:
                    createNewProject(sc);
                    break;
                case 2:
                    addMemberToProject(sc);
                    break;
                case 3:
                    createAndAssignTask(sc);
                    break;
                case 4:
                    viewAllProjects();
                    break;
                case 5:
                    deleteProject(sc);
                    break;
                case 6:
                    removeMemberFromProject(sc);
                case 7:
                    runProgressReport();
                    break;
                case 8:
                    System.out.println("返回主菜单...");
                    return;
                default:
                    System.out.println("无效选项，请重新选择");
            }
        }
    }

    //根据ID查找成员
    private static TeamMember findMemberById(String memberId) {
        for (TeamMember member : allMembers) {
            // 匹配成员ID
            if (member.getId().equals(memberId)) {
                return member;
            }
        }
        // 没找到返回null
        return null;
    }

    //管理员功能1：创建项目（存储到allProjects的Map中）
    private static void createNewProject(Scanner sc){
        System.out.println("==创建新项目==");
        System.out.println("请输入项目名称：");
        String projectName = sc.nextLine();
        //检查项目名称是否重复（Map的Key唯一，符合项目描述要求）
        if (allProjects.containsKey(projectName)) {
            System.out.println("创建失败：该项目名称已存在");
            return;
        }
        //输入项目其他信息
        System.out.println("请输入项目描述：");
        String description = sc.nextLine();
        //校验日期
        String deadline = "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); //关闭宽松模式（避免解析出2025-13-01这类无效日期）
        while (true) {
            System.out.println("请输入项目截止日期（格式：2025-12-01）：");
            deadline = sc.nextLine().trim();
            try {
                //若格式错误或日期无效会抛出异常
                sdf.parse(deadline);
                break;
            } catch (java.text.ParseException e) {
                System.out.println("日期格式错误！请按照YYYY-MM-DD格式输入（例如：2025-12-01）");
            }
        }
        //创建项目对象并存储
        Project newProject = new Project(projectName, description, deadline);
        allProjects.put(projectName, newProject);
        System.out.println("项目创建成功！项目名称：" + projectName);
    }

    //管理员功能2：添加项目成员
    private static void addMemberToProject(Scanner sc) {
        System.out.println("\n=== 给项目添加成员 ===");
        // 第一步：选择要操作的项目
        if (allProjects.isEmpty()) {
            System.out.println("暂无项目，请先创建项目");
            return;
        }
        System.out.println("当前所有项目：");
        for (String projectName : allProjects.keySet()) {
            System.out.println("- " + projectName);
        }
        System.out.println("请输入项目名称：");
        String projectName = sc.nextLine();
        Project targetProject = allProjects.get(projectName);
        if (targetProject == null) {
            System.out.println("项目不存在");
            return;
        }
        // 第二步：选择要添加的成员
        if (allMembers.isEmpty()) {
            System.out.println("暂无注册成员，请先让成员注册");
            return;
        }
        System.out.println("当前所有注册成员：");
        for (TeamMember member : allMembers) {
            System.out.println("ID：" + member.getId() + "，姓名：" + member.getName() + "，角色：" + member.getRole());
        }
        System.out.println("请输入要添加的成员ID：");
        String memberId = sc.nextLine();
        TeamMember targetMember = findMemberById(memberId); // 复用之前的辅助方法
        if (targetMember == null) {
            System.out.println("未找到该成员");
            return;
        }
        // 第三步：添加成员到项目（调用Project类的addMember方法）
        targetProject.addMember(targetMember);
        System.out.println("成员【" + targetMember.getName() + "】已成功添加到项目【" + projectName + "】");
    }

    //管理员功能3：创建任务,分配给项目内的成员
    private static void createAndAssignTask(Scanner sc) {
        System.out.println("\n=== 创建并分配任务 ===");
        // 第一步：选择任务所属项目
        if (allProjects.isEmpty()) {
            System.out.println("暂无项目，请先创建项目");
            return;
        }
        System.out.println("当前所有项目：");
        for (String projectName : allProjects.keySet()) {
            System.out.println("- " + projectName);
        }
        System.out.println("请输入任务所属项目名称：");
        String projectName = sc.nextLine();
        Project targetProject = allProjects.get(projectName);
        if (targetProject == null) {
            System.out.println("项目不存在");
            return;
        }
        // 第二步：选择任务分配的成员（必须是项目内的成员）
        Map<TeamMember, List<TaskItem>> memberTaskMap = targetProject.getMemberTaskMap();
        if (memberTaskMap.isEmpty()) {
            System.out.println("该项目暂无成员，请先添加成员");
            return;
        }
        System.out.println("项目【" + projectName + "】内的成员：");
        for (TeamMember member : memberTaskMap.keySet()) {
            System.out.println("ID：" + member.getId() + "，姓名：" + member.getName());
        }
        System.out.println("请输入任务分配的成员ID：");
        String memberId = sc.nextLine();
        TeamMember targetMember = null;
        for (TeamMember member : memberTaskMap.keySet()) {
            if (member.getId().equals(memberId)) {
                targetMember = member;
                break;
            }
        }
        if (targetMember == null) {
            System.out.println("该成员不在当前项目中，无法分配任务");
            return;
        }
        // 第三步：选择任务类型并输入信息（FeatureTask/BugReport）
        int taskType = -1;
        while(true){
            System.out.println("请选择任务类型：1.功能开发任务  2.缺陷修复任务");
            String typeInput = sc.nextLine().trim();
            try {
                taskType = Integer.parseInt(typeInput);
                if (taskType == 1 || taskType == 2) {
                    break; //输入有效，退出循环
                } else {
                    System.out.println("输入错误！请输入1或2");
                }
            } catch (NumberFormatException e) {
                System.out.println("输入无效！请输入数字1或2");
            }
        }

        System.out.println("请输入任务标题：");
        String title = sc.nextLine();
        System.out.println("请输入任务描述：");
        String description = sc.nextLine();

        String priority = "";
        while (true){
            System.out.println("请输入任务优先级（高/中/低）：");
            priority = sc.nextLine().trim();
            if (priority.equals("高") || priority.equals("中") || priority.equals("低")) {
                break; //输入有效
            } else {
                System.out.println("输入错误！优先级只能是“高”、“中”或“低”");
            }
        }

        // 第四步：创建对应类型的任务（多态：父类引用指向子类对象）
        TaskItem newTask = null;
        if (taskType == 1) {
            // 功能开发任务：输入专属属性“开发模块”
            System.out.println("请输入开发模块（如：登录模块）：");
            String module = sc.nextLine();
            newTask = new FeatureTask(title, description, priority, module);
        } else if (taskType == 2) {
            // 缺陷修复任务：输入专属属性“严重程度”
            String severity = "";
            while (true){
                System.out.println("请输入缺陷严重程度（高/中/低）：");
                severity = sc.nextLine().trim();
                if (severity.equals("高") || severity.equals("中") || severity.equals("低")) {
                    break; //输入有效
                } else {
                    System.out.println("输入错误！严重程度只能是“高”、“中”或“低”");
                }
            }
            newTask = new BugReport(title, description, priority, severity);
        }
        // 第五步：分配任务到项目和成员（调用Project类的assignTask方法）
        targetProject.assignTask(targetMember, newTask);
        System.out.println("\n任务创建并分配成功！任务详情：");
        newTask.displayDetails(); //多态展示任务详情
    }

    //管理员功能4：查看所有项目及状态（含项目内成员和任务数）
    private static void viewAllProjects() {
        System.out.println("\n=== 所有项目及状态 ===");
        if (allProjects.isEmpty()) {
            System.out.println("暂无项目");
            return;
        }
        // 遍历所有项目，展示核心信息
        for (Project project : allProjects.values()) {
            System.out.println("\n【项目名称】：" + project.getProjectName());
            System.out.println("【项目描述】：" + project.getProjectDescription());
            System.out.println("【截止日期】：" + project.getDeadline());
            // 展示项目内成员及任务数
            Map<TeamMember, List<TaskItem>> memberTaskMap = project.getMemberTaskMap();
            if (memberTaskMap.isEmpty()) {
                System.out.println("【项目成员】：暂无成员");
            } else {
                System.out.println("【项目成员及任务数】：");
                for (Map.Entry<TeamMember, List<TaskItem>> entry : memberTaskMap.entrySet()) {
                    TeamMember member = entry.getKey();
                    List<TaskItem> tasks = entry.getValue();
                    System.out.println("  - " + member.getName() + "（ID：" + member.getId() + "）：" + tasks.size() + "个任务");
                }
            }
            System.out.println("----------------------------------------");
        }
    }

    //管理员功能5：删除项目
    private static void deleteProject(Scanner sc) {
        System.out.println("请输入要删除的项目名称：");
        String name = sc.nextLine();
        if (allProjects.remove(name) != null) {
            System.out.println("项目删除成功！");
        } else {
            System.out.println("项目不存在！");
        }
    }

    //管理员功能6：移除项目成员
    private static void removeMemberFromProject(Scanner sc) {
        System.out.println("请输入项目名称：");
        String projectName = sc.nextLine();
        Project project = allProjects.get(projectName);
        if (project == null) {
            System.out.println("项目不存在");
            return;
        }

        System.out.println("请输入要移除的成员ID：");
        String memberId = sc.nextLine();
        // 查找成员
        TeamMember targetMember = null;
        for (TeamMember m : allMembers) {
            if (m.getId().equals(memberId)) {
                targetMember = m;
                break;
            }
        }
        if (targetMember == null) {
            System.out.println("成员不存在");
            return;
        }

        // 执行移除
        boolean removed = project.removeMember(targetMember);
        if (removed) {
            System.out.println("成员 " + targetMember.getName() + " 已从项目中移除");
        } else {
            System.out.println("该成员不在此项目中");
        }
    }

    //管理员功能7：生成项目进度报告（高级功能）
    private static void runProgressReport(){
        System.out.println("==项目进度报告==");
        if (allProjects.isEmpty()) {
            System.out.println("暂无项目数据");
            return;
        }
        for (Project project : allProjects.values()) {
            System.out.println("【项目名称】：" + project.getProjectName());
            System.out.println("【截止日期】：" + project.getDeadline());
            // 统计总任务数和已完成任务数
            int totalTasks = 0;
            int completedTasks = 0;
            Map<TeamMember, List<TaskItem>> memberTasks = project.getMemberTaskMap();
            for (List<TaskItem> tasks : memberTasks.values()) {
                totalTasks += tasks.size();
                for (TaskItem task : tasks) {
                    if (task.getStatus().equals("已完成")) {
                        completedTasks++;
                    }
                }
            }
            // 计算完成率
            double completionRate = totalTasks == 0 ? 0 : (double) completedTasks / totalTasks * 100;
            System.out.println("【任务完成率】：" + String.format("%.1f%%", completionRate)
                    + "（已完成：" + completedTasks + "/" + totalTasks + "）");
        }
    }
}


