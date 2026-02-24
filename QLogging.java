/// usr/bin/env jbang "$0" "$@" ; exit $?

//JAVA 17+

//RUNTIME_OPTIONS -Djava.util.logging.manager=org.jboss.logmanager.LogManager

// Update the Quarkus version to what you want here or run jbang with
// `-Dquarkus.version=<version>` to override it.
//DEPS io.quarkus:quarkus-bom:${quarkus.version:3.15.1}@pom
//DEPS io.quarkus:quarkus-picocli
//DEPS io.quarkus:quarkus-rest-client-reactive
//DEPS io.quarkus:quarkus-rest-client-reactive-jackson
// //DEPS io.quarkus:quarkus-arc

//Q:CONFIG quarkus.rest-client."jsonplaceholder".url=https://jsonplaceholder.typicode.com
//Q:CONFIG quarkus.rest-client.logging.scope=all
//Q:CONFIG quarkus.rest-client.logging.body-limit=5000

//Q:CONFIG quarkus.banner.enabled=false
//Q:CONFIG quarkus.log.level=WARN
//Q:CONFIG quarkus.log.min-level=TRACE
//Q:CONFIG quarkus.log.console.level=TRACE
//Q:CONFIG quarkus.log.console.format=%d{HH:mm:ss.SSS} %-5p [%c{1.}] (%t) %m%n
//Q:CONFIG quarkus.log.category."dev.gustavo.qlogging".level=INFO

package dev.gustavo.qlogging;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.stream.Stream;

@Command(name = "qlogging", description = "Quarkus Logging CLI Tool")
public class QLogging implements Runnable {

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose logging", defaultValue = "false")
    boolean verbose;

    @Parameters(index = "0", description = "The post ID to fetch from JSONPlaceholder", defaultValue = "1")
    int userId;

    private static final Logger logger = Logger.getLogger(QLogging.class.getName());

    @Inject
    PostService postService;

    public QLogging() {
    }

    @Override
    public void run() {
        // Dynamically configure logging level based on verbose flag
        if (verbose) {
            setLoggingLevel(Level.FINE);
            logger.info("Verbose logging enabled - FINE/DEBUG level for HTTP traffic");
        }

        // Call the service
        try {
            logger.info("Command: Requesting post with ID: " + userId);
            Post post = postService.fetchPost(userId);
            logger.info("Command: Post retrieved successfully");
            logger.fine("Command: Displaying post details");
            logger.info("  Title: " + post.title());
            logger.info("  Body: " + post.body());
            logger.info("Command completed successfully");
        } catch (Exception e) {
            logger.severe("Command: Error occurred - " + e.getMessage());
            logger.log(Level.SEVERE, "Command: Exception details:", e);
        }
    }

    private void setLoggingLevel(Level level) {
        LogManager logManager = LogManager.getLogManager();

        // Loggers to configure for dynamic level changes
        Stream.of("dev.gustavo.qlogging",
                        "org.jboss.resteasy.reactive.client.logging"
                )
                .map(logManager::getLogger)
                .filter(Objects::nonNull)
                .forEach(logger -> logger.setLevel(level));
    }

    @ApplicationScoped
    static class PostService {
        private static final Logger logger = Logger.getLogger(PostService.class.getName());

        @Inject
        @RestClient
        JsonPlaceholderClient client;

        public Post fetchPost(int postId) {
            logger.info("Service: Starting to fetch post with ID: " + postId);
            logger.fine("Service: Calling REST client endpoint");

            try {
                Post post = client.getPost(postId);
                logger.info("Service: Successfully retrieved post from API");
                logger.fine("Service: Post details - User ID: " + post.userId() + ", Post ID: " + post.id());
                logger.fine("Service: Post title: " + post.title());
                return post;
            } catch (Exception e) {
                logger.severe("Service: Failed to fetch post - " + e.getMessage());
                logger.log(Level.FINE, "Service: Exception stacktrace:", e);
                throw e;
            }
        }
    }

    @RegisterRestClient(configKey = "jsonplaceholder")
    interface JsonPlaceholderClient {
        @GET
        @Path("/posts/{id}")
        Post getPost(@PathParam("id") int id);
    }

    record Post(int userId, int id, String title, String body) {
    }

}

