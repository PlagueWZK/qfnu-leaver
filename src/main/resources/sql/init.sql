create table if not exists user
(
    id          char(10)                           not null comment '学号'
        primary key,
    name        varchar(50)                        not null comment '姓名',
    password    varchar(100)                       not null comment '密码',
    add_time    datetime default CURRENT_TIMESTAMP not null comment '加入时间',
    update_time datetime default CURRENT_TIMESTAMP not null comment '更新时间'
)
    comment '用户';

create table if not exists data
(
    id           char(10)                             not null comment 'ID'
        primary key,
    time         timestamp  default CURRENT_TIMESTAMP not null comment '操作时间',
    name         varchar(10)                          not null comment '姓名',
    stu_id       char(10)                             not null comment '学号',
    type         char(2)    default '短假'            not null comment '请假类型',
    is_leave     char       default '否'              not null comment '是否离校',
    reason       char(2)    default '事假'            not null comment '请假原因',
    description  varchar(255)                         not null comment '原因描述',
    destination  varchar(50)                          not null comment '目的地',
    start_time   datetime                             not null comment '开始时间',
    end_time     datetime                             null comment '结束时间',
    class_period varchar(30)                          null comment '节次',
    state        varchar(5) default '审核通过'        not null comment '审核状态',
    teacher      varchar(10)                          not null comment '审核人',
    constraint data_user_id_fk
        foreign key (stu_id) references user (id)
)
    comment '操作日志';

