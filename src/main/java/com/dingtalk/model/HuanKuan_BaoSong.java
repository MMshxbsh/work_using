package com.dingtalk.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 对应表 huankuan_baosong（见 huankuan_baosong.sql）
 */
@TableName("huankuan_baosong")
public class HuanKuan_BaoSong {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("conversationTitle")
    private String conversationTitle;

    @TableField("senderNick")
    private String senderNick;

    @TableField("createTime")
    private String createTime;

    @TableField("content")
    private String content;

    @TableField("shou_bie_code")
    private String shouBieCode;

    @TableField("city")
    private String city;

    @TableField("debtor")
    private String debtor;

    @TableField("debtMoney")
    private String debtMoney;

    @TableField("score")
    private String score;

    @TableField("ip")
    private String ip;

    @TableField("description")
    private String description;

    @TableField("addTime")
    private LocalDateTime addTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getConversationTitle() {
        return conversationTitle;
    }

    public void setConversationTitle(String conversationTitle) {
        this.conversationTitle = conversationTitle;
    }

    public String getSenderNick() {
        return senderNick;
    }

    public void setSenderNick(String senderNick) {
        this.senderNick = senderNick;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getShouBieCode() {
        return shouBieCode;
    }

    public void setShouBieCode(String shouBieCode) {
        this.shouBieCode = shouBieCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDebtor() {
        return debtor;
    }

    public void setDebtor(String debtor) {
        this.debtor = debtor;
    }

    public String getDebtMoney() {
        return debtMoney;
    }

    public void setDebtMoney(String debtMoney) {
        this.debtMoney = debtMoney;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getAddTime() {
        return addTime;
    }

    public void setAddTime(LocalDateTime addTime) {
        this.addTime = addTime;
    }
}
