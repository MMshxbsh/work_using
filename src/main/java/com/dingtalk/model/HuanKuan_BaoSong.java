package com.dingtalk.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 对应表 还款报送（见 huankuan_baosong.sql）
 */
@TableName("还款报送")
public class HuanKuan_BaoSong {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "created_at")
    private LocalDateTime createdAt;

    @TableField("消息群名称")
    private String conversationTitle;

    @TableField("消息发送者姓名")
    private String senderNick;

    @TableField("消息发送时间")
    private String createTime;

    @TableField("消息内容")
    private String content;

    @TableField("手别码")
    private String shouBieCode;

    @TableField("欠款人城市")
    private String city;

    @TableField("欠款人姓名")
    private String debtor;

    @TableField("还款金额")
    private String debtMoney;

    @TableField("评分")
    private String score;

    @TableField("ip")
    private String ip;

    @TableField("备注")
    private String description;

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
