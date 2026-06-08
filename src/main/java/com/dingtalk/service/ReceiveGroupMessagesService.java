package com.dingtalk.service;

import com.dingtalk.mapper.HuanKuanBaoSongMapper;
import com.dingtalk.model.HuanKuan_BaoSong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import static com.dingtalk.utils.LuckySayUtils.lucky_say_random;

/**
 * 招商银行信用卡外包作业-还款报送服务
 */
@Service
public class ReceiveGroupMessagesService {

    private static final Logger log = LoggerFactory.getLogger(ReceiveGroupMessagesService.class);
    private static final ThreadLocal<String> log_collector = new ThreadLocal<>();
    private static final int MAX_CONTENT_LEN = 255;
//    private static final int MAX_SHOU_BIE_CODE_LEN = 10;
//    private static final int MAX_CITY_LEN = 50;
//    private static final int MAX_DEBTOR_LEN = 50;
//    private static final int MAX_DEBT_MONEY_LEN = 50;
//    private static final int MAX_SCORE_LEN = 10;
//    private static final int MAX_IP_LEN = 255;
//    private static final int MAX_DESCRIPTION_LEN = 255;

    private final HuanKuanBaoSongMapper huanKuanBaoSongMapper;
    private final TransactionTemplate transactionTemplate;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")   //通常只是 IntelliJ IDEA 的静态检查过于严格导致的误报，可以通过在字段上添加
    public ReceiveGroupMessagesService(HuanKuanBaoSongMapper huanKuanBaoSongMapper, TransactionTemplate transactionTemplate) {
        this.huanKuanBaoSongMapper = huanKuanBaoSongMapper;
        this.transactionTemplate = transactionTemplate;
    }

//
    public String process_message(String conversationTitle, String senderNick, String createTime, String content) {
        try {

            log_collector.remove();
            
            if (!validateContent(conversationTitle, senderNick, createTime, content)) {
                return log_collector.get();
            }

            List<HuanKuan_BaoSong> recordList = parseContent(conversationTitle, senderNick, createTime, content);
            if (recordList == null || recordList.isEmpty()) {
                return log_collector.get();
            }

            if (!saveToDatabase(conversationTitle, senderNick, createTime, content, recordList)) {
                return log_collector.get();
            }

            // 日志需要的msg
            String msg = "✔成功保存" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content;
            log.info(msg);
            // 群里返回给at用户的msg
            String lucky_say = lucky_say_random();
            log_collector.set(lucky_say);
            return log_collector.get();

        } finally {
            log_collector.remove();
        }

    }

    private boolean validateContent(String conversationTitle, String senderNick, String createTime, String content) {
        if (content.isEmpty()) {
            String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据为空！";
            log.error(msg);
            log_collector.set(msg);
            return false;
        } else if (content.trim().isEmpty()) {
            String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据只有空格！";
            log.error(msg);
            log_collector.set(msg);
            return false;
        }
        if (content.length() > MAX_CONTENT_LEN) {
            String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content
                    + "\n有误，具体原因为：整行正文长度超过" + MAX_CONTENT_LEN + "个字符，当前为" + content.length() + "个字符！";
            log.error(msg);
            log_collector.set(msg);
            return false;
        }

        return true;
    }

    private List<HuanKuan_BaoSong> parseContent(String conversationTitle, String senderNick, String createTime, String content) {
        content = content.replaceAll("^[\\n\\s]+", "");
        List<HuanKuan_BaoSong> recordList = new ArrayList<>();
        try {
            String[] lines = content.split("\n");

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                int lastOpenBracket = line.indexOf("#");
                int lastCloseBracket = line.lastIndexOf('#');
                boolean hasValidBrackets = lastOpenBracket != -1 && lastCloseBracket != -1
                        && lastOpenBracket < lastCloseBracket;
                if(!hasValidBrackets){
                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在‘" + createTime + "’报送的数据：\n" + content
                            + "\n有误，具体原因为：数据格式有误，数据中没有使用#号圈住“今日回款、...诉保、冻结时间”！"+"\n具体位于:"+line;
                    log.error(msg);
                    log_collector.set(msg);
                    return null;
                }

                String bracketContent = line.substring(lastOpenBracket + 1, lastCloseBracket);
                String[] segments = bracketContent.trim().split("\\s+");
                boolean hasThreeSegments = segments.length == 3;
                if(!hasThreeSegments){
                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在‘" + createTime + "’时间报送的数据：\n" + content
                            + "\n有误，具体原因为：数据格式有误，#号数据的数量错误！\n"+"注意：#号只能用来圈住“今日回款、...诉保、冻结时间”，不要随便使用#号"+"\n具体位于:"+line;
                    log.error(msg);
                    log_collector.set(msg);
                    return null;
                }

                boolean isLastSegmentValidDate = false;
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                    LocalDate.parse(segments[2], formatter);  // 尝试解析 "20260528"
                    isLastSegmentValidDate = true;
                } catch (DateTimeParseException e) {
                    isLastSegmentValidDate = false;
                }

                if(!isLastSegmentValidDate){
                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在‘" + createTime + "’时间报送的数据：\n" + content
                            + "\n有误，具体原因为：数据格式有误，#号内冻结时间错误！\n"+"注意：#号只能用来圈住“今日回款、...诉保、冻结时间”，不要随便使用#号"+"\n具体位于:"+line;
                    log.error(msg);
                    log_collector.set(msg);
                    return null;
                }

                if(!(segments[0].matches("^[1-9]\\d*$") && segments[1].matches("^[\\u4e00-\\u9fa5]+$") && segments[2].matches("^\\d{8}$"))){
                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content
                            + "\n有误，具体原因为：数据格式有误，#号内数据有误！\n" +"注意：#号只能用来圈住“今日回款、...诉保、冻结时间”，不要随便使用#号"+"\n具体位于:"+line;
                    log.error(msg);
                    log_collector.set(msg);
                    return null;
                }

//                String[] parts = line.split("\\s+");
//                if (parts.length < 6) {
//                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在‘" + createTime + "’时间报送的数据：\n" + content +
//                            "\n解析失败，因为某一行的数据格式有误，字段数不足6个，具体位于：" + line;
//                    log.error(msg);
//                    log_collector.set(msg);
//                    return null;
//                }

                HuanKuan_BaoSong entity = new HuanKuan_BaoSong();
                entity.setConversationTitle(conversationTitle);
                entity.setSenderNick(senderNick);
                entity.setCreateTime(createTime);
                entity.setContent(content);
                entity.setTodayMoney(segments[0]);
                entity.setCourt(segments[1]);
                entity.setFreezeTime(segments[2]);

                recordList.add(entity);
            }

            if (recordList.isEmpty()) {
                String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content +
                        "\n数据格式有误，解析为空！";
                log.error(msg);
                log_collector.set(msg);
            }

            return recordList;
        } catch (Exception e) {
            String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content +
                    "\n在解析时出现未知错误！";
            log.error(msg, e);
            log_collector.set(msg);
            return null;
        }
    }

    protected boolean saveToDatabase(String conversationTitle, String senderNick, String createTime, String content, List<HuanKuan_BaoSong> recordList) {
        final boolean[] success = {true};

        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus status) {
                try {
                    for (HuanKuan_BaoSong record : recordList) {
                        if (!insertRecord(record)) {
                            status.setRollbackOnly();
                            success[0] = false;
                            return;
                        }
                    }
                } catch (Exception e) {
                    status.setRollbackOnly();
                    success[0] = false;
                    String msg = "⚠" + conversationTitle + "成员" + senderNick + "在" + createTime + "时间报送的数据：\n" + content +
                            "\n解析成功，但存入数据库失败，请技术人员排查！";
                    log.error(msg, e);
                    log_collector.set(msg);
                }
            }
        });

        return success[0];
    }


    private boolean insertRecord(HuanKuan_BaoSong record) {
        try {
            int affected = huanKuanBaoSongMapper.insert(record);
            if (affected <= 0) {
                String msg = "⚠" + record.getConversationTitle() + "成员" + record.getSenderNick() + "在" + record.getCreateTime() + "\n没有成功插入数据库表时，数据库未出现新增行！";
                log.error(msg);
                log_collector.set(msg);
                return false;
            } else {
                log.info("✔" + record.getConversationTitle() + "成员" + record.getSenderNick() + "在" + record.getCreateTime() +"\n成功保存到数据库！");
                return true;
            }
        } catch (Exception e) {
            String msg = "⚠" + record.getConversationTitle() + "成员" + record.getSenderNick() + "在" + record.getCreateTime() + "\n插入数据库时出现未知错误！";
            log.error(msg, e);
            log_collector.set(msg);
            return false;
        }
    }

}
