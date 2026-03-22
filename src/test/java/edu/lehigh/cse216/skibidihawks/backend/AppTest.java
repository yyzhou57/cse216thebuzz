package edu.lehigh.cse216.skibidihawks.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

import java.util.*;
import com.google.gson.*;

/**
 * Unit test for simple App.
 */
public class AppTest extends TestCase {

    Javalin app = Javalin.create(config -> {
        config.requestLogger.http((ctx, ms) -> {
            System.out.printf("%s%n", "=".repeat(42));
            System.out.printf("%s\t%s\t%s%nfull url: %s%n", ctx.scheme(), ctx.method().name(), ctx.path(),
                    ctx.fullUrl());
        });
        // set up static file serving. See:
        // https://javalin.io/documentation#staticfileconfig
        config.staticFiles.add(staticFiles -> {
            staticFiles.directory = "src/main/resources/public"; // Absolute path
            staticFiles.location = Location.EXTERNAL; // Serve from file system
        });
    });

    /*
     * Test the get method
     */
    public void testGetAllPosts() {
        app.get("/posts", ctx -> {
            // Assert the response status is 200 (OK)
            assertEquals(200, ctx.status());
            // Assert the content type is application/json
            assertEquals("application/json", ctx.header("Content-Type"));
        });
    }

    public void testPostMethod() {
        app.post("/posts", ctx -> {
            // Assert the response status is 201 (OK)
            assertEquals(201, ctx.status());
            // Assert the content type is application/json
            assertEquals("application/json", ctx.header("Content-Type"));
        });
    }

    public void testPutMethod() {
        app.put("/posts/{id}", ctx -> {
            // Assert the response status is 200 (OK)
            assertEquals(200, ctx.status());
            // Assert the content type is application/json
            assertEquals("application/json", ctx.header("Content-Type"));
        });
    }

    public void testDeleteMethod() {
        app.delete("/posts/{id}", ctx -> {
            // Assert the response status is 200 (OK)
            assertEquals(200, ctx.status());
            // Assert the content type is application/json
            assertEquals("application/json", ctx.header("Content-Type"));
        });
    }

    public void testGetCommentsForPost() {
        app.get("/posts/1/comments", ctx -> {
            // Assert the response status is 200 (OK)
            assertEquals(200, ctx.status());
            // Assert the content type is application/json
            assertEquals("application/json", ctx.header("Content-Type"));
        });
    }

}
