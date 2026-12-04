package com.example.lms;

import com.example.lms.dto.request.CourseRequest;
import com.example.lms.dto.request.GroupRequest;
import com.example.lms.dto.request.ScheduleRequest;
import com.example.lms.dto.request.StudentRequest;
import com.example.lms.dto.request.TeacherRequest;
import com.example.lms.dto.response.CourseResponse;
import com.example.lms.dto.response.GroupResponse;
import com.example.lms.dto.response.ScheduleResponse;
import com.example.lms.dto.response.StudentResponse;
import com.example.lms.dto.response.TeacherResponse;
import com.example.lms.entity.Course;
import com.example.lms.entity.Group;
import com.example.lms.entity.Schedule;
import com.example.lms.entity.Teacher;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.GroupRepository;
import com.example.lms.repository.ScheduleRepository;
import com.example.lms.repository.StudentRepository;
import com.example.lms.repository.TeacherRepository;
import com.example.lms.scheduler.ScheduleCleanupScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(webEnvironment =  SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Testcontainers
public class LmsIntegrationTests {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private ScheduleRepository scheduleRepository;
    @Autowired
    private ScheduleCleanupScheduler scheduleCleanupScheduler;

    @BeforeEach
    @AfterEach
    void cleanDatabase() {
        scheduleRepository.deleteAll();
        studentRepository.deleteAll();
        courseRepository.deleteAll();
        groupRepository.deleteAll();
        teacherRepository.deleteAll();
    }

    @Test
    void shouldManageStudentGroupsAndForbidRemovingLastGroup() {

        Group group1 = new Group();
        group1.setName("GROUP-1");
        group1 = groupRepository.save(group1);

        Group group2 = new Group();
        group2.setName("GROUP-2");
        group2 = groupRepository.save(group2);

        ResponseEntity<StudentResponse> createdResp = restTemplate.postForEntity(
                "/api/students", new StudentRequest("Юра", "Волков", Set.of(group1.getId())), StudentResponse.class);
        assertEquals(HttpStatus.CREATED, createdResp.getStatusCode());
        assertNotNull(createdResp.getBody());
        Long studentId = createdResp.getBody().id();

        ResponseEntity<StudentResponse> addedResp = restTemplate.postForEntity(
                "/api/students/{studentId}/groups/{groupId}", null, StudentResponse.class, studentId, group2.getId());
        assertEquals(HttpStatus.OK, addedResp.getStatusCode());
        assertNotNull(addedResp.getBody());
        assertEquals(2, addedResp.getBody().groups().size());

        ResponseEntity<StudentResponse> removedFirstResp = restTemplate.exchange(
                "/api/students/{studentId}/groups/{groupId}", HttpMethod.DELETE, null, StudentResponse.class, studentId, group1.getId());
        assertEquals(HttpStatus.OK, removedFirstResp.getStatusCode());
        assertNotNull(removedFirstResp.getBody());
        assertEquals(1, removedFirstResp.getBody().groups().size());

        ResponseEntity<String> conflictResp = restTemplate.exchange(
                "/api/students/{studentId}/groups/{groupId}", HttpMethod.DELETE, null, String.class, studentId, group2.getId());
        assertEquals(HttpStatus.CONFLICT, conflictResp.getStatusCode());
    }

    @Test
    void shouldCleanupOnlySchedulesOlderThanOneYear() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Светка");
        teacher.setLastName("Соколова");
        teacher = teacherRepository.save(teacher);

        Course course = new Course();
        course.setName("Spring Boot");
        course.setTeacher(teacher);
        course = courseRepository.save(course);

        Group group = new Group();
        group.setName("SPRINGBOOT-2026");
        group = groupRepository.save(group);

        Schedule oldSchedule = new Schedule();
        oldSchedule.setGroup(group);
        oldSchedule.setTeacher(teacher);
        oldSchedule.setCourse(course);
        oldSchedule.setStartTime(LocalDateTime.now().minusYears(2).minusHours(2));
        oldSchedule.setEndTime(LocalDateTime.now().minusYears(2));
        scheduleRepository.save(oldSchedule);

        Schedule freshSchedule = new Schedule();
        freshSchedule.setGroup(group);
        freshSchedule.setTeacher(teacher);
        freshSchedule.setCourse(course);
        freshSchedule.setStartTime(LocalDateTime.now().plusDays(1));
        freshSchedule.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        freshSchedule = scheduleRepository.save(freshSchedule);

        scheduleCleanupScheduler.deleteOldSchedules();

        List<Schedule> remaining = scheduleRepository.findAll();
        assertEquals(1, remaining.size());
        assertEquals(freshSchedule.getId(), remaining.get(0).getId());
    }

    @Test
    void shouldCreateFullLmsFlowAndFetchSchedules() {

        ResponseEntity<TeacherResponse> teacherResp = restTemplate.postForEntity(
                "/api/teachers", new TeacherRequest("Иван", "Петров"), TeacherResponse.class);
        assertEquals(HttpStatus.CREATED, teacherResp.getStatusCode());
        TeacherResponse teacher = teacherResp.getBody();
        assertNotNull(teacher);

        ResponseEntity<CourseResponse> courseResp = restTemplate.postForEntity(
                "/api/courses", new CourseRequest("Java Core", "База Java", teacher.id()), CourseResponse.class);
        assertEquals(HttpStatus.CREATED, courseResp.getStatusCode());
        CourseResponse course = courseResp.getBody();
        assertNotNull(course);

       ResponseEntity<GroupResponse> groupResp = restTemplate.postForEntity(
               "/api/groups", new GroupRequest("JAVA-2026"), GroupResponse.class);
       assertEquals(HttpStatus.CREATED, groupResp.getStatusCode());
       GroupResponse group = groupResp.getBody();
       assertNotNull(group);

        ResponseEntity<StudentResponse> studentResp = restTemplate.postForEntity(
                "/api/students", new StudentRequest("Алексей", "Смирнов", Set.of(group.id())), StudentResponse.class);
        assertEquals(HttpStatus.CREATED, studentResp.getStatusCode());
        assertNotNull(studentResp.getBody());
        assertEquals(1, studentResp.getBody().groups().size());

        ScheduleRequest scheduleRequest = new ScheduleRequest(
                group.id(),
                teacher.id(),
                course.id(),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 11, 30)
        );

        ResponseEntity<ScheduleResponse> scheduleResp = restTemplate.postForEntity(
                "/api/schedules", scheduleRequest, ScheduleResponse.class);
        assertEquals(HttpStatus.CREATED, scheduleResp.getStatusCode());
        assertNotNull(scheduleResp.getBody());
        assertEquals("Иван Петров", scheduleResp.getBody().teacherFullName());


        ResponseEntity<String> groupScheduleResp = restTemplate.getForEntity(
                "/api/schedules/group/{groupId}", String.class, group.id());
        assertEquals(HttpStatus.OK, groupScheduleResp.getStatusCode());
        assertNotNull(groupScheduleResp.getBody());
        assertTrue(groupScheduleResp.getBody().contains("Java Core"));


        ResponseEntity<String> teacherScheduleResp = restTemplate.getForEntity(
                "/api/schedules/teacher/{teacherId}", String.class, teacher.id());
        assertEquals(HttpStatus.OK, teacherScheduleResp.getStatusCode());
        assertNotNull(teacherScheduleResp.getBody());
        assertTrue(teacherScheduleResp.getBody().contains("JAVA-2026"));

    }
}
