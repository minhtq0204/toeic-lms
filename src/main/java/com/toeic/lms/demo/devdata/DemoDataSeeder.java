package com.toeic.lms.demo.devdata;

import com.toeic.lms.demo.attempt.dto.AttemptInProgressView;
import com.toeic.lms.demo.attempt.dto.AttemptResultView;
import com.toeic.lms.demo.attempt.dto.SubmitAttemptRequest;
import com.toeic.lms.demo.attempt.service.AttemptService;
import com.toeic.lms.demo.auth.dto.RegisterRequest;
import com.toeic.lms.demo.auth.dto.StudentJoinRequest;
import com.toeic.lms.demo.auth.dto.StudentTokenResponse;
import com.toeic.lms.demo.auth.dto.TeacherResponse;
import com.toeic.lms.demo.auth.repository.TeacherRepository;
import com.toeic.lms.demo.auth.service.AuthService;
import com.toeic.lms.demo.auth.service.StudentJoinService;
import com.toeic.lms.demo.classroom.dto.ClassResponse;
import com.toeic.lms.demo.classroom.dto.CreateClassRequest;
import com.toeic.lms.demo.classroom.service.ClassroomService;
import com.toeic.lms.demo.common.security.AuthPrincipal;
import com.toeic.lms.demo.quiz.dto.AssignQuizRequest;
import com.toeic.lms.demo.quiz.dto.CreateQuizRequest;
import com.toeic.lms.demo.quiz.dto.QuestionTeacherView;
import com.toeic.lms.demo.quiz.dto.QuizTeacherView;
import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.service.AssignmentService;
import com.toeic.lms.demo.quiz.service.QuizService;
import com.toeic.lms.demo.vocab.dto.ImportVocabResponse;
import com.toeic.lms.demo.vocab.service.VocabListService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Tạo dữ liệu mẫu để kiểm thử bằng tay. CHỈ chạy khi bật profile "demo":
 *   SPRING_PROFILES_ACTIVE=demo
 *
 * Dữ liệu tạo ra (đi qua đúng các service như khi gọi API, nên audit log cũng có đủ):
 * - 2 giáo viên: giaovien1@demo.local và giaovien2@demo.local, mật khẩu Demo@1234
 * - Giáo viên 1 có lớp "TOEIC 650+ (demo)" với 20 từ từ sample-vocab.csv
 * - Quiz "Unit 1 - đã giao" (10 câu, 2 dạng), đã giao cho lớp, hạn nộp sau 7 ngày
 * - Quiz "Unit 1 - bản nháp" (5 câu), chưa giao
 * - Học sinh "An" đã làm và nộp quiz đã giao, đúng 7/10 câu
 * - Giáo viên 2 có một lớp riêng, dùng để thử "giáo viên khác nhận 404"
 *
 * Chạy lại khi dữ liệu đã có thì bỏ qua (dựa vào email giáo viên 1).
 * Mã lớp được in ra log khi khởi động, để học sinh vào lớp bằng Swagger.
 */
@Component
@Profile("demo")
@Slf4j
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    static final String TEACHER_1_EMAIL = "giaovien1@demo.local";
    static final String TEACHER_2_EMAIL = "giaovien2@demo.local";
    static final String PASSWORD = "Demo@1234";

    private final TeacherRepository teacherRepository;
    private final AuthService authService;
    private final ClassroomService classroomService;
    private final VocabListService vocabListService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final StudentJoinService studentJoinService;
    private final AttemptService attemptService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (teacherRepository.findByEmailIgnoreCase(TEACHER_1_EMAIL).isPresent()) {
            log.info("[demo] Dữ liệu mẫu đã có, bỏ qua. Đăng nhập: {} / {}", TEACHER_1_EMAIL, PASSWORD);
            return;
        }

        try {
            // 1. Hai giáo viên
            TeacherResponse teacher1 = authService.register(new RegisterRequest(TEACHER_1_EMAIL, PASSWORD, "Cô Lan (demo)"));
            TeacherResponse teacher2 = authService.register(new RegisterRequest(TEACHER_2_EMAIL, PASSWORD, "Thầy Minh (demo)"));

            // 2. Các thao tác của giáo viên 1 (đặt giáo viên 1 làm người đang đăng nhập, để audit log ghi đúng người)
            actAs(AuthPrincipal.teacher(teacher1.id()));
            ClassResponse classroom = classroomService.createClass(teacher1.id(), new CreateClassRequest("TOEIC 650+ (demo)"));

            ImportVocabResponse vocab;
            try (InputStream csv = new ClassPathResource("demo/sample-vocab.csv").getInputStream()) {
                vocab = vocabListService.importFromCsv(teacher1.id(), classroom.id(), "Unit 1 - Business", csv);
            }

            QuizTeacherView assignedQuiz = quizService.createQuiz(teacher1.id(), vocab.id(), new CreateQuizRequest(
                    "Unit 1 - đã giao", 10, List.of(QuestionType.WORD_TO_MEANING, QuestionType.CLOZE)));
            QuizTeacherView draftQuiz = quizService.createQuiz(teacher1.id(), vocab.id(), new CreateQuizRequest(
                    "Unit 1 - bản nháp", 5, List.of(QuestionType.WORD_TO_MEANING)));

            assignmentService.assign(teacher1.id(), assignedQuiz.id(),
                    new AssignQuizRequest(classroom.id(), Instant.now().plus(7, ChronoUnit.DAYS)));

            // 3. Học sinh An vào lớp, làm bài và nộp: đúng 7 câu đầu, sai 3 câu cuối
            StudentTokenResponse an = studentJoinService.join(new StudentJoinRequest(classroom.joinCode(), "An"));
            AuthPrincipal anPrincipal = AuthPrincipal.student(an.studentId(), an.classId());
            actAs(anPrincipal);
            AttemptInProgressView attempt = attemptService.startAttempt(anPrincipal, assignedQuiz.id());
            AttemptResultView result = attemptService.submitAttempt(anPrincipal, attempt.attemptId(),
                    new SubmitAttemptRequest(answersWithCorrectCount(assignedQuiz.questions().content(), 7)));

            // 4. Giáo viên 2 có một lớp riêng
            actAs(AuthPrincipal.teacher(teacher2.id()));
            ClassResponse otherClass = classroomService.createClass(teacher2.id(), new CreateClassRequest("Lớp của giáo viên 2"));

            log.info("""

                    ================= [demo] ĐÃ TẠO DỮ LIỆU MẪU =================
                    Giáo viên 1 : {} / {}   (lớp id={}, mã lớp {})
                    Giáo viên 2 : {} / {}   (lớp id={})
                    Danh sách từ: id={} ({} từ)
                    Quiz đã giao: id={}  |  Quiz nháp chưa giao: id={}
                    Học sinh An đã nộp bài: attempt id={}, điểm {}/{}
                    Học sinh mới: POST /api/auth/student-join với joinCode {} và một tên khác "An"
                    ==============================================================
                    """,
                    TEACHER_1_EMAIL, PASSWORD, classroom.id(), classroom.joinCode(),
                    TEACHER_2_EMAIL, PASSWORD, otherClass.id(),
                    vocab.id(), vocab.itemCount(),
                    assignedQuiz.id(), draftQuiz.id(),
                    result.attemptId(), result.score(), result.totalQuestions(),
                    classroom.joinCode());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** Đặt người "đang đăng nhập" cho các lần gọi service tiếp theo (giống JwtAuthenticationFilter làm). */
    private void actAs(AuthPrincipal principal) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }

    /** Trả lời đúng correctCount câu đầu, các câu sau chọn đáp án kế bên (sai). */
    private List<SubmitAttemptRequest.Answer> answersWithCorrectCount(List<QuestionTeacherView> questions, int correctCount) {
        List<SubmitAttemptRequest.Answer> answers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            QuestionTeacherView q = questions.get(i);
            int chosen = i < correctCount ? q.correctIndex() : (q.correctIndex() + 1) % 4;
            answers.add(new SubmitAttemptRequest.Answer(q.id(), chosen));
        }
        return answers;
    }
}
