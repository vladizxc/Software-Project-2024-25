package festivalmanager.festival;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * defines the file location for the festivalPlanImage
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	/**
	 * defines the file location for the festivalPlanImage
	 * @param registry
	 */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/uploads/**")
			.addResourceLocations("file:./uploads/");
	}
}