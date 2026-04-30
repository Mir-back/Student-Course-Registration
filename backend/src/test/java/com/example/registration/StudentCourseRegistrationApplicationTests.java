package com.example.registration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentCourseRegistrationApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void publicUserCanSearchCourses() throws Exception {
		mockMvc.perform(get("/api/courses")
						.param("search", "database"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].code").value("CS220"));
	}

	@Test
	void adminCanCreateCourse() throws Exception {
		String payload = """
				{
				  "code": "CS450",
				  "title": "Spring Boot Workshop",
				  "description": "REST APIs, security, validation, and testing.",
				  "category": "Computer Science",
				  "instructor": "Dr. Java",
				  "credits": 3,
				  "capacity": 18,
				  "available": true,
				  "averageRating": 4.8,
				  "reviewCount": 12
				}
				""";

		mockMvc.perform(post("/api/courses")
						.with(httpBasic("admin", "admin123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value("CS450"));
	}

	@Test
	void userCannotCreateCourse() throws Exception {
		mockMvc.perform(post("/api/courses")
						.with(httpBasic("user", "user123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void managerCanApprovePendingEnrollment() throws Exception {
		String enrollmentPayload = """
				{
				  "student": {
				    "studentNumber": "S9001",
				    "fullName": "Aruzhan Test",
				    "email": "aruzhan.test@example.com",
				    "major": "Computer Science",
				    "yearLevel": 2
				  },
				  "courseId": 1,
				  "note": "I need this class for my study plan."
				}
				""";

		String created = mockMvc.perform(post("/api/enrollments")
						.with(httpBasic("user", "user123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(enrollmentPayload))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(created);
		if (!matcher.find()) {
			throw new AssertionError("Enrollment id was not returned: " + created);
		}
		long enrollmentId = Long.parseLong(matcher.group(1));

		mockMvc.perform(patch("/api/enrollments/{id}/approve", enrollmentId)
						.with(httpBasic("manager", "manager123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"managerComment\":\"Approved for current semester.\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("APPROVED"));
	}

	@Test
	void existingStudentNumberCanRegisterAnotherCourseWithoutServerError() throws Exception {
		String firstEnrollment = """
				{
				  "student": {
				    "studentNumber": "S1007",
				    "fullName": "Student User",
				    "email": "first.email@example.com",
				    "major": "Computer Science",
				    "yearLevel": 2
				  },
				  "courseId": 1,
				  "note": "First request."
				}
				""";

		String secondEnrollment = """
				{
				  "student": {
				    "studentNumber": "S1007",
				    "fullName": "Student User",
				    "email": "updated.email@example.com",
				    "major": "Computer Science",
				    "yearLevel": 2
				  },
				  "courseId": 2,
				  "note": "Second request."
				}
				""";

		mockMvc.perform(post("/api/enrollments")
						.with(httpBasic("user", "user123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(firstEnrollment))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/enrollments")
						.with(httpBasic("user", "user123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(secondEnrollment))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.studentNumber").value("S1007"))
				.andExpect(jsonPath("$.courseCode").value("CS220"));
	}

}
