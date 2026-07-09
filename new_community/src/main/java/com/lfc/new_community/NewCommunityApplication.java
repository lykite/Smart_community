package com.lfc.new_community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@MapperScan("com.lfc.new_community.mapper")
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class NewCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(NewCommunityApplication.class, args);
        System.out.println("=====================================");
        System.out.println("  智慧社区管理系统启动成功!");
        System.out.println("  访问地址: http://localhost:8181/api");
        System.out.println("  Knife4j文档: http://localhost:8181/api/doc.html");
        System.out.println("=====================================");
    }

}
