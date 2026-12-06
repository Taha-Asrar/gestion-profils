package ma.fstt.gestionprofils.web;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(AuthResource.class);
        register(ProfilResource.class);
        register(DroitResource.class);
        register(ApiExceptionMapper.class);
        register(JacksonFeature.class);
    }
}
