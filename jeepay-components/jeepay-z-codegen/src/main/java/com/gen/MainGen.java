package com.gen;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.io.File;
import java.sql.Types;

/*
* 代码生成器
*
* @author terrfly
* @site https://www.jeepay.vip
* @date 2021/6/8 17:47
*/
public class MainGen {

    public static final String THIS_MODULE_NAME = "jeepay-components/jeepay-z-codegen"; //当前项目名称

    public static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/jeepay-plus?useUnicode=true&characterEncoding=UTF-8&serverTimezone=GMT%2B8";
    public static final String DB_USERNAME = "root";
    public static final String DB_PASSWD = "root";

    // 多个用,  拼接
    //public static final String TABLE_NAMES= "t_sys_entitlement,t_sys_role,t_sys_user,t_sys_user_auth";
    public static final String TABLE_NAMES= "t_pay_order";

    public static void main(String[] args) {

        String projectPath = System.getProperty("user.dir");  //获取当前项目的 文件夹地址

        if(!projectPath.endsWith(THIS_MODULE_NAME)){  //解决IDEA中 项目目录问题
            projectPath += File.separator + THIS_MODULE_NAME;
        }
        final String outputDir = projectPath + "/src/main/java";


        FastAutoGenerator.create(DB_URL, DB_USERNAME, DB_PASSWD)
                .globalConfig(builder -> builder
                        .author("[mybatis plus generator]")
                        .outputDir(outputDir)
                        .commentDate("yyyy-MM-dd")
                        .disableOpenDir()
                        .dateType(DateType.ONLY_DATE)
                )
                .packageConfig(builder -> builder
                        .parent("com.jeequan.jeepay")
                        .entity("db.entity")
                        .mapper("service.mapper")
                        .service("delete_delete")
                        .serviceImpl("service.impl")
                        .xml("service.mapper")
                //不生成controller    //不生成services
                ).templateConfig(builder -> builder.disable(TemplateType.CONTROLLER, TemplateType.SERVICE))

                .strategyConfig(builder -> builder
                        .addInclude(TABLE_NAMES.split(","))
                        .addTablePrefix("t_")
                        .entityBuilder().naming(NamingStrategy.underline_to_camel)
                        .entityBuilder().columnNaming(NamingStrategy.underline_to_camel)
                        .entityBuilder().enableLombok()
                        .entityBuilder().mapperBuilder().enableBaseResultMap()

                )

                .dataSourceConfig( builder ->  builder.typeConvertHandler( (globalConfig, typeRegistry, metaInfo) -> {
                    int typeCode = metaInfo.getJdbcType().TYPE_CODE;
                    if (typeCode == Types.TINYINT) {
                        // 自定义类型转换
                        return DbColumnType.BYTE;
                    }
                    return typeRegistry.getColumnType(metaInfo);
                }))

                .templateEngine(new FreemarkerTemplateEngine())

                .execute();

    }


}
