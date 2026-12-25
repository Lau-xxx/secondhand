package com.example.secondhand.config;

import com.example.secondhand.security.AccountTypeInterceptor;
import com.example.secondhand.security.AdminRoleInterceptor;
import com.example.secondhand.security.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC 配置类
 *
 * 负责注册登录拦截器，
 * 并配置不需要登录即可访问的接口。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private AccountTypeInterceptor accountTypeInterceptor;

    @Autowired
    private AdminRoleInterceptor adminRoleInterceptor;

    @Autowired
    private UploadProperties uploadProperties;

    /**
     * 注册项目中的三个权限拦截器
     *
     * <p>执行顺序为：</p>
     *
     * <ol>
     *     <li>判断是否登录；</li>
     *     <li>判断账号类型是否匹配；</li>
     *     <li>判断管理员角色是否匹配。</li>
     * </ol>
     *
     * @param registry Spring MVC 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // 拦截所有的请求路径
                .addPathPatterns("/**")
                // 排除路径：白名单，这些请求不会被上面的拦截器拦截，直接放行，不需要登录校验
                .excludePathPatterns(publicPathPatterns());

        registry.addInterceptor(accountTypeInterceptor)
                // 拦截所有的请求路径
                .addPathPatterns("/**")
                // 排除路径：白名单，这些请求不会被上面的拦截器拦截，直接放行，不需要登录校验
                .excludePathPatterns(publicPathPatterns());
    }

    /**
     * 配置公开访问路径
     *
     * <p>这些接口不要求登录即可访问。</p>
     *
     * @return 不需要登录的路径数组
     */
    private String[] publicPathPatterns() {
        return new String[]{
                "/login",
                "/login/user",
                "/login/refresh",
                "/login/logout",
                "/user/register",
                "/error",
                "/files/**",
                "/banner/list",
                "/type/list",
                "/goods/page",
                "/goods/detail/*",
                "/ws/**"
        };
    }

    /**
     * 配置本地图片访问路径
     *
     * @param registry Spring 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // 获取上传文件的根目录，转为绝对路径，并规范化
        Path rootPath = Paths.get(uploadProperties.getPath())
                .toAbsolutePath()
                .normalize();

        // 把本地磁盘路径转为URI字符串格式
        String location = rootPath.toUri().toString();

        // 保证路径末尾带 /，Spring资源位置要求
        if (!location.endsWith("/")) {
            location += "/";
        }

        /*
        * 注册资源映射：访问url前缀 → 映射到磁盘真实目录
        * addResourceHandler()：浏览器访问的 URL 匹配规则
        * addResourceLocations()：服务器磁盘真实物理位置
         */
        registry.addResourceHandler(uploadProperties.getBaseUrl() + "**").addResourceLocations(location);
    }
}
