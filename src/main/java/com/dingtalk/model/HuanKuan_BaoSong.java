package com.dingtalk.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对应表 还款报送（见 huankuan_baosong.sql）
 */
@Data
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

    @TableField("今日回款")
    private String todayMoney;

    @TableField("法院")
    private String court;

    @TableField("冻结时间")
    private String freezeTime;


}
