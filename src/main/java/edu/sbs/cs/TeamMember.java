package edu.sbs.cs;

public class TeamMember {
    private String id;
    private String name;
    private String password;
    private String role;

    //角色常量
    public static final String role_user = "User";
    public static final String role_admin = "Admin";

    //构造方法
    public TeamMember(String id, String name, String password, String role) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.role = role;
        //合法性校验
        if(!role.equals(role_user) && !role.equals(role_admin)){
            throw new IllegalArgumentException("角色只能是："+role_user+"或"+role_admin);
        }
    }

    //getter
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
