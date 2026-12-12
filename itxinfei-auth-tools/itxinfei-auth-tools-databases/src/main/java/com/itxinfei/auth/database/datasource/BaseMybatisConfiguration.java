package com.itxinfei.auth.database.datasource;


import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.itxinfei.auth.base.id.IdGenerate;
import com.itxinfei.auth.base.id.SnowflakeIdGenerate;
import com.itxinfei.auth.database.mybatis.typehandler.FullLikeTypeHandler;
import com.itxinfei.auth.database.mybatis.typehandler.LeftLikeTypeHandler;
import com.itxinfei.auth.database.mybatis.typehandler.RightLikeTypeHandler;
import com.itxinfei.auth.database.parsers.TenantWebMvcConfigurer;
import com.itxinfei.auth.database.properties.DatabaseProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Mybatis 常用重用拦截器。
 * <p>MyBatis-Plus 3.5.x 起 PaginationInterceptor / ISqlParser / BlockAttackSqlParser 已移除，
 * 统一改为 MybatisPlusInterceptor + 各类 InnerInterceptor。</p>
 */
public abstract class BaseMybatisConfiguration {
    private final DatabaseProperties databaseProperties;

    public BaseMybatisConfiguration(DatabaseProperties databaseProperties) {
        this.databaseProperties = databaseProperties;
    }

    /**
     * 分页与防攻击插件，自动识别数据库类型
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        if (Boolean.TRUE.equals(this.databaseProperties.getIsBlockAttack())) {
            // 攻击 SQL 阻断
            interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        }
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }


    /**
     * Mybatis Plus 注入器
     */
    @Bean("myMetaObjectHandler")
    public MetaObjectHandler getMyMetaObjectHandler(@Qualifier("snowflakeIdGenerate") IdGenerate<Long> idGenerate) {
        return new MyMetaObjectHandler(idGenerate);
    }

    /**
     * id生成 机器码， 单机配置1即可。 集群部署，每个实例自增1即可。
     */
    @Bean("snowflakeIdGenerate")
    public IdGenerate getIdGenerate(@Value("${id-generator.machine-code:1}") Long machineCode) {
        return new SnowflakeIdGenerate(machineCode);
    }

    /**
     * 租户信息拦截器
     */
    @Bean
    @ConditionalOnProperty(name = "itxinfei-auth.database.isMultiTenant", havingValue = "true", matchIfMissing = true)
    public TenantWebMvcConfigurer getTenantWebMvcConfigurer() {
        return new TenantWebMvcConfigurer();
    }

    /**
     * Mybatis 自定义的类型处理器，用于左模糊查询
     */
    @Bean
    public LeftLikeTypeHandler getLeftLikeTypeHandler() {
        return new LeftLikeTypeHandler();
    }

    /**
     * Mybatis 自定义的类型处理器，用于右模糊查询
     */
    @Bean
    public RightLikeTypeHandler getRightLikeTypeHandler() {
        return new RightLikeTypeHandler();
    }

    /**
     * Mybatis 自定义的类型处理器，用于全模糊查询
     */
    @Bean
    public FullLikeTypeHandler getFullLikeTypeHandler() {
        return new FullLikeTypeHandler();
    }
}
