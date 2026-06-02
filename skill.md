com.dingtalk.configuration：存放远程长连接的配置
com.dingtalk.mapper：Springboot的Mapper层文件夹
com.dingtalk.model：存放Springboot-MybatisPlus的实体类
com.dingtalk.controller.CallbackListener：远程长连接的启动器，启动后，项目可连接到钉钉服务器，可以对钉钉服务器进行消息监听、接收request、使用Webhook方式进行消息发送
com.dingtalk.service：Springboot的Service层文件夹（，由于该项目结构简单，因此该项目不将Service层分为Service抽象类和Service实现类，而是将Service层统一）
com.dingtalk.service.ReceiveGroupMessagesService：当CallbackListener接收到request后，会调用ReceiveGroupMessagesService中的方法做 数据检验、数据提取、存入数据库的动作
com.dingtalk.service.SendGroupMessagesService：当CallbackListener想要发送数据时，会调用SendMessagesService中的send方法做发送

从钉钉接收的消息，将保存到本地MySQL数据库（数据库配置见application.properties）的“东诚福州工商银行项目”数据库的“还款报送”表中，
表的结构记录在“还款报送.sql”中

钉钉接收的消息格式举例如下：

举例1：
01E 福州 刘娟 3000 5.55分 ip6222340053489331/6222370191632476/6222330076454784 5.12还款

举例2：
01D 福州 林超 300 0.555分 ip4270300026670330

可以发现1次消息只有1行，1行最多可以有7个字段，最后一个字段可有可无
前6个字段按顺序分别对应还款报送表里的手别码、欠款人城市、欠款人姓名、还款金额、评分、ip字段，第7个字段对应”还款报送“表里的备注字段

每次接收到一条消息，就把这条消息解析，解析出来的手别码、欠款人城市、欠款人姓名、还款金额、评分、ip、备注（可能没有这个字段）
与原有的conversationTitle(对应表中的‘消息群名称’字段)、senderNick(对应表中的‘消息发送者姓名’字段)、createTime(对应表中的‘消息发送时间’字段)、content(对应表中的‘消息内容’字段)插入到”还款报送“表中