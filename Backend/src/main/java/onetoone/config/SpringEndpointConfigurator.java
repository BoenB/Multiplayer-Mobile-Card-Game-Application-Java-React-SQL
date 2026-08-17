package onetoone.config;

import jakarta.websocket.server.ServerEndpointConfig;

public class SpringEndpointConfigurator extends ServerEndpointConfig.Configurator {
    @Override
    public <T> T getEndpointInstance(Class<T> endpointClass) throws InstantiationException {
        return SpringContext.beanFactory().createBean(endpointClass); // autowired, post-processed
    }
}