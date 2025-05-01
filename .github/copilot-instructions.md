# Java Enterprise Development Guidelines for AWS

## Architecture Principles

### 1. Hexagonal Architecture
- Implement domain-driven design (DDD) principles
- Separate core business logic from external concerns
- Use ports and adapters pattern:
  - `domain/` - Core business logic
  - `application/` - Use cases and application services
  - `infrastructure/` - External implementations (AWS services, databases)
  - `api/` - API endpoints and controllers

### 2. AWS Lambda Best Practices
- Use AWS Lambda Powertools for Java for:
  - Structured logging
  - Distributed tracing
  - Metrics
- Implement handler classes following single responsibility principle
- Use dependency injection (recommend Dagger for minimal cold start)
- Implement circuit breakers for external service calls

### 3. Testing Strategy
- Code Coverage Requirements:
  - Minimum 85% overall code coverage
  - 100% coverage for domain logic
  - 100% coverage for error handling paths
  - 90% coverage for infrastructure code
- Unit Tests:
  ```java
  @Test
  void shouldFollowGivenWhenThenPattern() {
      // Given - Setup
      // When - Action
      // Then - Verification
  }
  ```
- Integration Tests:
  - Use TestContainers for local testing
  - Implement API tests using AWS SAM local
  - Use WireMock for external service mocking
  - Implement contract tests with Spring Cloud Contract
- Performance Tests:
  - Load testing with Gatling
  - Chaos testing with AWS Fault Injection Simulator
  - Performance regression testing in CI/CD
- Test Quality Gates:
  - JaCoCo for code coverage enforcement
  - Mutation testing with PIT
  - SonarQube quality gates:
    - Maintainability rating: A
    - Reliability rating: A
    - Security rating: A
    - Technical debt ratio < 5%
    - Duplicated lines < 3%

### 4. Code Style Guidelines
- Follow Google Java Style Guide
- Use Lombok for reducing boilerplate
- Implement Builder pattern for complex objects
- Use Optional<T> for null safety
- Implement proper exception handling hierarchy

### 5. AWS Service Integration Patterns
- Use AWS SDK v2 for async operations
- Implement retry patterns with exponential backoff
- Use AWS X-Ray for distributed tracing
- Implement proper error handling with AWS service clients

### 6. Performance Optimization
- Minimize cold starts:
  - Use SnapStart for Java functions
  - Keep deployment package small
  - Use GraalVM native image when possible
- Implement caching strategies:
  - Use AWS Lambda SnapStart
  - Implement response caching with API Gateway
  - Use DynamoDB DAX for frequently accessed data

### 7. Security Best Practices
- Use AWS Secrets Manager for sensitive data
- Implement least privilege IAM roles
- Use AWS Parameter Store for configuration
- Implement input validation at API Gateway
- Use AWS WAF for web application security
- Security Scanning Requirements:
  - OWASP dependency check
  - Snyk vulnerability scanning
  - AWS CodeGuru security reviews
  - Container scanning with Trivy
  - SAST with SonarQube
  - DAST with OWASP ZAP
- Secure Coding Standards:
  - Input validation with Bean Validation
  - Output encoding with OWASP Java Encoder
  - CSRF protection
  - Rate limiting implementation
  - Secure logging practices
  - Secrets detection in CI/CD

### 8. Monitoring and Observability
```yaml
# Required Monitoring Implementation
Metrics:
  - Business KPIs:
    - Transaction success rate
    - Business error rate
    - Domain-specific metrics
  - Technical metrics:
    - Latency (p50, p90, p99)
    - Error rates by category
    - Cold starts
    - Memory utilization
    - CPU utilization
    - Integration point health
    - Circuit breaker status
    - Cache hit rates
    
Tracing:
  - Distributed tracing with X-Ray
  - Business transaction tracing
  - Error correlation
  - Performance bottleneck analysis
  
Logging:
  - Structured JSON logging
  - Correlation IDs
  - Business context inclusion
  - PII data masking
  - Log level standards:
    - ERROR: Business/system failures
    - WARN: Potential issues
    - INFO: Business events
    - DEBUG: Technical details
```

### 9. CI/CD Pipeline
- Use AWS CodePipeline with:
  - Code quality gates (SonarQube)
  - Security scanning
  - Infrastructure as Code validation
  - Integration testing
  - Canary deployments

### 10. Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/company/
│   │       ├── domain/      # Business logic
│   │       ├── application/ # Use cases
│   │       ├── infrastructure/ # AWS integration
│   │       └── api/        # Lambda handlers
│   └── resources/
│       └── log4j2.xml
test/
├── unit/
├── integration/
└── e2e/
```

### 11. Documentation Requirements
- API Documentation:
  - OpenAPI/Swagger specifications
  - API versioning strategy
  - Error response standards
  - Rate limiting documentation
- Technical Documentation:
  - Architecture decision records (ADRs)
  - Sequence diagrams for flows
  - Component interaction diagrams
  - Infrastructure architecture
  - Disaster recovery procedures
- Operational Documentation:
  - Runbooks for common issues
  - Troubleshooting guides
  - Deployment procedures
  - Rollback procedures
  - Production access procedures

### 12. Code Quality Standards
```java
// Required code quality configurations
jacoco {
    minimumCoverage = 0.85
    excludes = ['**/config/**', '**/model/**']
    violationRules {
        rule {
            element = 'CLASS'
            limit {
                counter = 'BRANCH'
                minimum = 0.85
            }
        }
    }
}

// SonarQube quality gates
sonar {
    properties {
        property 'sonar.coverage.exclusions', '**/config/**'
        property 'sonar.cpd.exclusions', '**/model/**'
        property 'sonar.java.coveragePlugin', 'jacoco'
        property 'sonar.dynamicAnalysis', 'reuseReports'
        property 'sonar.junit.reportsPath', 'build/test-results/test'
        property 'sonar.java.spotbugs.reportPaths', 'build/reports/spotbugs/main.xml'
    }
}
```

## Code Quality and Coverage Standards

### 1. Code Coverage Requirements
- Mandatory coverage thresholds enforced in CI/CD:
  - Unit tests: 85% line coverage
  - Integration tests: 70% line coverage
  - Overall project coverage: 80% line coverage
- Configure JaCoCo Maven plugin:
  ```xml
  <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <executions>
          <execution>
              <goals>
                  <goal>prepare-agent</goal>
              </goals>
          </execution>
          <execution>
              <id>coverage-report</id>
              <phase>test</phase>
              <goals>
                  <goal>report</goal>
              </goals>
              <configuration>
                  <rules>
                      <rule>
                          <element>CLASS</element>
                          <excludes>
                              <exclude>*Test</exclude>
                              <exclude>*IT</exclude>
                              <exclude>*.di.*</exclude>
                          </excludes>
                          <limits>
                              <limit>
                                  <counter>LINE</counter>
                                  <value>COVEREDRATIO</value>
                                  <minimum>0.85</minimum>
                              </limit>
                              <limit>
                                  <counter>BRANCH</counter>
                                  <value>COVEREDRATIO</value>
                                  <minimum>0.80</minimum>
                              </limit>
                          </limits>
                      </rule>
                  </rules>
              </configuration>
          </execution>
      </executions>
  </plugin>
  ```

### 2. Static Analysis Requirements
- SonarQube Quality Gates:
  - Zero critical or blocker issues
  - Technical debt ratio < 5%
  - Duplicate code < 3%
  - Code smells per 1000 lines < 5
  - Cyclomatic complexity per method < 10
  - Cognitive complexity per method < 15
  - Test coverage thresholds met
- Spotbugs configuration:
  ```xml
  <plugin>
      <groupId>com.github.spotbugs</groupId>
      <artifactId>spotbugs-maven-plugin</artifactId>
      <configuration>
          <effort>Max</effort>
          <threshold>Low</threshold>
          <failOnError>true</failOnError>
          <plugins>
              <plugin>
                  <groupId>com.h3xstream.findsecbugs</groupId>
                  <artifactId>findsecbugs-plugin</artifactId>
              </plugin>
          </plugins>
      </configuration>
  </plugin>
  ```

### 3. Testing Excellence Standards
- Unit Test Requirements:
  ```java
  @Test
  void should_ActionName_When_Condition() {
      // Given
      var expectedResult = ...;
      var testInput = ...;

      // When
      var result = systemUnderTest.execute(testInput);

      // Then
      assertThat(result)
          .isNotNull()
          .satisfies(r -> {
              assertThat(r.getField()).isEqualTo(expectedResult);
              assertThat(r.getStatus()).isEqualTo(Status.SUCCESS);
          });
  }
  ```
- Mutation Testing Standards:
  - Use PIT Mutation Testing
  - Minimum mutation score: 75%
  - Configure PIT Maven plugin:
  ```xml
  <plugin>
      <groupId>org.pitest</groupId>
      <artifactId>pitest-maven</artifactId>
      <configuration>
          <targetClasses>
              <param>com.company.domain.*</param>
              <param>com.company.application.*</param>
          </targetClasses>
          <targetTests>
              <param>com.company.*Test</param>
          </targetTests>
          <mutationThreshold>75</mutationThreshold>
          <coverageThreshold>85</coverageThreshold>
      </configuration>
  </plugin>
  ```

### 4. Performance Standards
- Response Time SLAs:
  - P95 < 500ms for API calls
  - P99 < 1000ms for API calls
  - Maximum latency < 2000ms
- Resource Constraints:
  - Lambda memory usage < 512MB
  - Total package size < 50MB
  - Cold start < 2 seconds
  - DB connections < 10 per Lambda
- Performance Testing:
  ```java
  @Test
  @Tag("performance")
  void should_MeetLatencyRequirements() {
      // Given
      int requestCount = 1000;
      Duration expectedP95 = Duration.ofMillis(500);
      
      // When
      List<Duration> latencies = IntStream.range(0, requestCount)
          .mapToObj(i -> measureLatency(() -> 
              systemUnderTest.execute(testInput)))
          .collect(Collectors.toList());
      
      // Then
      Duration p95 = calculatePercentile(latencies, 95);
      assertThat(p95).isLessThan(expectedP95);
  }
  ```

### 5. Security Standards
- OWASP Dependency Check:
  ```xml
  <plugin>
      <groupId>org.owasp</groupId>
      <artifactId>dependency-check-maven</artifactId>
      <configuration>
          <failBuildOnCVSS>7</failBuildOnCVSS>
          <assemblyAnalyzerEnabled>false</assemblyAnalyzerEnabled>
      </configuration>
  </plugin>
  ```
- Security Scanning Requirements:
  - Run OWASP ZAP for API security testing
  - Use Snyk for container security
  - AWS Config rules for infrastructure
  - Regular penetration testing
- Input Validation:
  ```java
  @Validated
  public class RequestDTO {
      @NotNull
      @Size(min = 1, max = 100)
      private String id;
      
      @Pattern(regexp = "^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")
      private String email;
      
      @ValidEnum(enumClass = Status.class)
      private String status;
  }
  ```

### 6. Documentation Requirements
- API Documentation:
  ```java
  /**
   * Process the customer order with validation and error handling.
   *
   * @param orderId The unique identifier of the order (must be UUID)
   * @param context The Lambda execution context
   * @return OrderResult containing the processing outcome
   * @throws OrderNotFoundException if order doesn't exist
   * @throws ValidationException if order data is invalid
   * @throws SecurityException if permission is denied
   */
  @Tracing(segmentName = "ProcessOrder")
  @Metrics(namespace = "Orders")
  @Logging(logEvent = true)
  public OrderResult processOrder(String orderId, Context context)
  ```
- Architecture Decision Records (ADRs):
  ```markdown
  # 1. Use Circuit Breaker for External Services
  
  Date: 2025-05-01
  
  ## Status
  Accepted
  
  ## Context
  External service calls need resilience...
  
  ## Decision
  Implement circuit breaker using resilience4j...
  
  ## Consequences
  Improved fault tolerance...
  ```

## Implementation Guidelines

### 1. Lambda Handler Template
```java
public class ApiHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {
    private static final Logger logger = LogManager.getLogger(ApiHandler.class);
    private final ObjectMapper objectMapper;
    private final ServiceComponent serviceComponent;

    public ApiHandler() {
        this.objectMapper = new ObjectMapper();
        this.serviceComponent = DaggerServiceComponent.create();
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        try {
            // Request validation
            // Business logic execution
            // Response mapping
        } catch (Exception e) {
            logger.error("Error processing request", e);
            return ErrorResponse.of(e);
        }
    }
}
```

### 2. Error Handling
```java
public class ErrorResponse {
    public static APIGatewayProxyResponseEvent of(Exception e) {
        if (e instanceof BusinessException) {
            return response(400, e.getMessage());
        }
        if (e instanceof SecurityException) {
            return response(403, "Access denied");
        }
        return response(500, "Internal server error");
    }
}
```

### 3. Testing Patterns
```java
@Test
void shouldHandleBusinessOperation() {
    // Given
    var input = TestData.validRequest();
    var handler = new ApiHandler();

    // When
    var response = handler.handleRequest(input, context);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(200);
    assertThat(response.getBody()).contains("expectedData");
}
```

## Review Guidelines

### Code Review Checklist
- [ ] Proper error handling implemented
- [ ] Logging statements are meaningful
- [ ] Unit tests follow Given/When/Then
- [ ] Integration tests implemented
- [ ] Performance tests added for critical paths
- [ ] Security best practices followed
- [ ] Code coverage meets minimum requirements
- [ ] Documentation is complete and accurate
- [ ] API contracts are validated
- [ ] Error scenarios are tested
- [ ] Monitoring is properly configured
- [ ] Security scanning passed
- [ ] Infrastructure as Code validated
- [ ] Performance benchmarks met
- [ ] Technical debt addressed
- [ ] Accessibility requirements met
- [ ] Internationalization supported
- [ ] CI/CD pipeline updated