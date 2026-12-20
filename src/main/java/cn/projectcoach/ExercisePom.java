package cn.projectcoach;

/**
 * Builds a self-contained {@code pom.xml} for a generated Spring exercise.
 * The dependency coordinates deliberately mirror {@code acceptance-pom.xml}
 * (the exact set the exercise's own assertions are compiled against), so any
 * Spring API the learner writes against resolves both in the IDE and in
 * {@code mvn test}.
 */
final class ExercisePom {
    static final String FILE = "pom.xml";
    private static final String BOOT = "3.3.5";
    private static final String MOCKITO = "5.25.0";
    private static final String BYTE_BUDDY = "1.18.17";
    private static final String MYBATIS = "3.0.3";
    private static final String NACOS = "2.4.3";
    private static final String[] STARTERS = {
            "spring-boot-starter-web",
            "spring-boot-starter-validation",
            "spring-boot-starter-jdbc",
            "spring-boot-starter-aop",
            "spring-boot-starter-data-redis",
            "spring-boot-starter-security",
            "spring-boot-starter-websocket",
            "spring-boot-starter-batch",
    };

    private ExercisePom() { }

    static String spring(String id, String packageName) {
        if (id == null || !id.matches("[a-z0-9][a-z0-9-]*")) throw new IllegalArgumentException("非法题目 ID：" + id);
        String group = packageName == null || packageName.isBlank() ? "cn.practice" : packageName;
        StringBuilder text = new StringBuilder();
        text.append("<project xmlns=\"http://maven.apache.org/POM/4.0.0\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd\">\n")
                .append("  <modelVersion>4.0.0</modelVersion>\n")
                .append("  <parent>\n    <groupId>org.springframework.boot</groupId>\n    <artifactId>spring-boot-starter-parent</artifactId>\n    <version>").append(BOOT).append("</version>\n    <relativePath/>\n  </parent>\n")
                .append("  <groupId>").append(group).append("</groupId>\n")
                .append("  <artifactId>practice-").append(id).append("</artifactId>\n")
                .append("  <version>1.0.0</version>\n")
                .append("  <packaging>jar</packaging>\n")
                .append("  <name>project-coach ").append(id).append("</name>\n")
                .append("  <description>与本题随题断言相同的依赖坐标；无需在宿主项目里再补 Spring 依赖。</description>\n")
                .append("  <properties>\n    <java.version>21</java.version>\n    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>\n")
                .append("    <mockito.version>").append(MOCKITO).append("</mockito.version>\n    <byte-buddy.version>").append(BYTE_BUDDY).append("</byte-buddy.version>\n  </properties>\n")
                .append("  <dependencies>\n")
                .append(dependency("org.springframework.boot", "spring-boot-starter", null, false));
        for (String starter : STARTERS) text.append(dependency("org.springframework.boot", starter, null, false));
        return build(text);
    }

    private static String build(StringBuilder text) {
        text.append("    <dependency>\n      <groupId>org.mybatis.spring.boot</groupId>\n      <artifactId>mybatis-spring-boot-starter</artifactId>\n      <version>").append(MYBATIS).append("</version>\n    </dependency>\n")
                .append("    <dependency>\n      <groupId>org.springframework.kafka</groupId>\n      <artifactId>spring-kafka</artifactId>\n    </dependency>\n")
                .append("    <dependency>\n      <groupId>com.alibaba.nacos</groupId>\n      <artifactId>nacos-client</artifactId>\n      <version>").append(NACOS).append("</version>\n    </dependency>\n")
                .append("    <dependency>\n      <groupId>org.springframework.boot</groupId>\n      <artifactId>spring-boot-starter-test</artifactId>\n      <scope>test</scope>\n    </dependency>\n")
                .append("    <dependency>\n      <groupId>org.springframework.security</groupId>\n      <artifactId>spring-security-test</artifactId>\n      <scope>test</scope>\n    </dependency>\n")
                .append("    <dependency>\n      <groupId>com.h2database</groupId>\n      <artifactId>h2</artifactId>\n      <scope>test</scope>\n    </dependency>\n")
                .append("  </dependencies>\n")
                .append("  <!-- 本题源码与随题断言都在本目录：源码按主代码编译，断言只按测试代码编译。 -->\n")
                .append("  <build>\n    <sourceDirectory>${project.basedir}</sourceDirectory>\n    <testSourceDirectory>${project.basedir}</testSourceDirectory>\n    <plugins>\n      <plugin>\n        <groupId>org.apache.maven.plugins</groupId>\n        <artifactId>maven-compiler-plugin</artifactId>\n        <configuration>\n          <excludes>\n            <exclude>AcceptanceTest.java</exclude>\n          </excludes>\n          <testIncludes>\n            <include>AcceptanceTest.java</include>\n          </testIncludes>\n        </configuration>\n      </plugin>\n    </plugins>\n  </build>\n</project>\n");
        return text.toString();
    }

    private static String dependency(String groupId, String artifactId, String version, boolean test) {
        StringBuilder xml = new StringBuilder("    <dependency>\n      <groupId>").append(groupId).append("</groupId>\n      <artifactId>").append(artifactId).append("</artifactId>\n");
        if (version != null) xml.append("      <version>").append(version).append("</version>\n");
        if (test) xml.append("      <scope>test</scope>\n");
        return xml.append("    </dependency>\n").toString();
    }

    static String packageOf(String source) {
        var matcher = java.util.regex.Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;").matcher(source);
        return matcher.find() ? matcher.group(1) : "";
    }
}
