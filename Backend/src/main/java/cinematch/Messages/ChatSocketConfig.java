<<<<<<<< HEAD:Backend/src/main/java/cinematch/Messages/chat/ChatSocketConfig.java
package cinematch.Messages.chat;
========
package cinematch.Messages;
>>>>>>>> origin/main:Backend/src/main/java/cinematch/Messages/ChatSocketConfig.java

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class ChatSocketConfig {
	@Bean
	public ServerEndpointExporter serverEndpointExporter() {
		return new ServerEndpointExporter();
	}

}
