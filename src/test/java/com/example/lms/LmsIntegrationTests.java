package com.example.lms;

import com.example.lms.entity.Course;
import com.example.lms.entity.Group;
import com.example.lms.entity.Schedule;
import com.example.lms.entity.Teacher;
import com.example.lms.scheduler.ScheduleCleanupScheduler;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import com.example.lms.dto.request.CourseRequest;
import com.example.lms.dto.request.GroupRequest;
import com.example.lms.dto.request.ScheduleRequest;
import com.example.lms.dto.request.StudentRequest;
import com.example.lms.dto.request.TeacherRequest;
import com.example.lms.dto.response.CourseResponse;
import com.example.lms.dto.response.GroupResponse;
import com.example.lms.dto.response.StudentResponse;
import com.example.lms.dto.response.TeacherResponse;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.GroupRepository;
import com.example.lms.repository.ScheduleRepository;
import com.example.lms.repository.StudentRepository;
import com.example.lms.repository.TeacherRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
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
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    void shouldManageStudentGroupsAndForbidRemovingLastGroup() throws Exception {

        Group group1 = new Group();
        group1.setName("GROUP-1");
        group1 = groupRepository.save(group1);

        Group group2 = new Group();
        group2.setName("GROUP-2");
        group2 = groupRepository.save(group2);

        String studentJson = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new StudentRequest("Юра", "Волков", Set.of(group1.getId())))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        StudentResponse student = objectMapper.readValue(studentJson, StudentResponse.class);

        mockMvc.perform(post("/api/students/{studentId}/groups/{groupId}", student.id(), group2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups.length()").value(2));

        mockMvc.perform(delete("/api/students/{studentId}/groups/{groupId}", student.id(), group1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups.length()").value(1));

        mockMvc.perform(delete("/api/students/{studentId}/groups/{groupId}", student.id(), group2.getId()))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldCleanupOnlySchedulesOlderThanOneYear() throws Exception {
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

        Schedule freshSchedule = new Schedule();
        freshSchedule.setGroup(group);
        freshSchedule.setTeacher(teacher);
        freshSchedule.setCourse(course);
        freshSchedule.setStartTime(LocalDateTime.now().plusDays(1));
        freshSchedule.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        scheduleRepository.save(freshSchedule);

        scheduleCleanupScheduler.deleteOldSchedules();

        assertEquals(1, scheduleRepository.findAll().size());
    }


    @Test
    void shouldCreateFullLmsFlowAndFetchSchedules() throws Exception {

        String teacherJson = mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new TeacherRequest("Иван", "Петров"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        TeacherResponse teacher = objectMapper.readValue(teacherJson, TeacherResponse.class);

        String courseJson = mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CourseRequest("Java Core", "База Java", teacher.id()))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        CourseResponse course = objectMapper.readValue(courseJson, CourseResponse.class);

        String groupJson = mockMvc.perform(post("/api/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new GroupRequest("JAVA-2026"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        GroupResponse group = objectMapper.readValue(groupJson, GroupResponse.class);

        String studentJson = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new StudentRequest("Алексей", "Смирнов", Set.of(group.id())))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.groups[0].name").value("JAVA-2026"))
                .andReturn().getResponse().getContentAsString();
        StudentResponse student = objectMapper.readValue(studentJson, StudentResponse.class);

        ScheduleRequest scheduleRequest = new ScheduleRequest(
                group.id(),
                teacher.id(),
                course.id(),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 11, 30)
        );

        mockMvc.perform(post("/api/schedules")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(scheduleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.teacherFullName").value("Иван Петров"));

        mockMvc.perform(get("/api/schedules/group/{groupId}", group.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].courseName").value("Java Core"));

        mockMvc.perform(get("/api/schedules/teacher/{teacherId}", teacher.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].groupName").value("JAVA-2026"));
    }
}
