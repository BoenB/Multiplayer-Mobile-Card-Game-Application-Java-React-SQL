package onetoone.config;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.*;
import org.springframework.stereotype.Component;

@Component
public class SpringContext implements ApplicationContextAware {
    private static ApplicationContext ctx;
    @Override public void setApplicationContext(ApplicationContext applicationContext) {
        ctx = applicationContext;
    }
    public static AutowireCapableBeanFactory beanFactory() {
        return ctx.getAutowireCapableBeanFactory();
    }
}