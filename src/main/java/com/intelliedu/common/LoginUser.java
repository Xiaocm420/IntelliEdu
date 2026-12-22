package com.intelliedu.common;

/**
 * 登录后存入 HttpSession 的用户信息，不含密码哈希。
 */
public class LoginUser implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String role;
    private String displayName;
    private Long studentId;

    public LoginUser() {
    }

    public LoginUser(Long id, String username, String role, String displayName, Long studentId) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.displayName = displayName;
        this.studentId = studentId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
}
