package used_market.domain;

import java.sql.Date;

public class Member {
    private String memberId;
    private String password;
    private String name;
    private String nickname;
    private String phone;
    private String region;
    private double mannerScore;
    private Date joinDate;

    public Member() {
    }

    public Member(String memberId, String password, String name, String nickname,
                  String phone, String region, double mannerScore, Date joinDate) {
        this.memberId = memberId;
        this.password = password;
        this.name = name;
        this.nickname = nickname;
        this.phone = phone;
        this.region = region;
        this.mannerScore = mannerScore;
        this.joinDate = joinDate;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public double getMannerScore() {
        return mannerScore;
    }

    public void setMannerScore(double mannerScore) {
        this.mannerScore = mannerScore;
    }

    public Date getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }
}
