/*
 Navicat Premium Data Transfer

 Source Server         : 本地连接
 Source Server Type    : MySQL
 Source Server Version : 80046 (8.0.46)
 Source Host           : localhost:3306
 Source Schema         : 东诚福州工商银行项目

 Target Server Type    : MySQL
 Target Server Version : 80046 (8.0.46)
 File Encoding         : 65001

 Date: 29/05/2026 10:58:13
*/



CREATE TABLE IF NOT EXISTS `还款报送` (
                                    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                                    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                    `消息群名称` VARCHAR(255) COMMENT '消息群名称',
                                    `消息发送者姓名` VARCHAR(100) COMMENT '消息发送者姓名',
                                    `消息发送时间` VARCHAR(50) COMMENT '消息发送时间',
                                    `消息内容` TEXT COMMENT '消息内容',
                                    `今日回款` VARCHAR(50) COMMENT '今日回款',
                                    `法院` VARCHAR(100) COMMENT '法院',
                                    `冻结时间` VARCHAR(20) COMMENT '冻结时间'
                                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='还款报送记录表'

