package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditEntityType;
import com.toeic.lms.demo.audit.service.AuditService;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.error.ErrorResponse.FieldErrorDetail;
import com.toeic.lms.demo.common.error.NotFoundException;
import com.toeic.lms.demo.common.error.ValidationException;
import com.toeic.lms.demo.quiz.dto.CreateQuizRequest;
import com.toeic.lms.demo.quiz.dto.QuestionTeacherView;
import com.toeic.lms.demo.quiz.dto.QuizTeacherView;
import com.toeic.lms.demo.quiz.dto.UpdateQuestionRequest;
import com.toeic.lms.demo.quiz.entity.Question;
import com.toeic.lms.demo.quiz.entity.QuestionOption;
import com.toeic.lms.demo.quiz.entity.Quiz;
import com.toeic.lms.demo.quiz.generator.AnswerNormalizer;
import com.toeic.lms.demo.quiz.generator.GeneratedQuestion;
import com.toeic.lms.demo.quiz.generator.VocabWord;
import com.toeic.lms.demo.quiz.repository.QuestionOptionRepository;
import com.toeic.lms.demo.quiz.repository.QuestionRepository;
import com.toeic.lms.demo.quiz.repository.QuizRepository;
import com.toeic.lms.demo.vocab.entity.VocabItem;
import com.toeic.lms.demo.vocab.entity.VocabList;
import com.toeic.lms.demo.vocab.repository.VocabItemRepository;
import com.toeic.lms.demo.vocab.repository.VocabListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Nghiệp vụ quiz cho giáo viên: tạo quiz từ danh sách từ, xem, sửa và xóa câu hỏi.
 *
 * Mọi hàm đều kiểm tra quyền trước: quiz phải thuộc lớp của giáo viên đang đăng nhập,
 * không thì trả 404 (giống lớp học và danh sách từ vựng).
 */
@Service
@RequiredArgsConstructor
public class QuizService {

    private static final int MAX_PAGE_SIZE = 100;

    private final VocabListRepository vocabListRepository;
    private final VocabItemRepository vocabItemRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizGenerationService quizGenerationService;
    private final QuestionLoader questionLoader;
    private final AuditService auditService;

    // ------------------------------------------------------------------
    // Tạo quiz
    // ------------------------------------------------------------------

    @Transactional
    public QuizTeacherView createQuiz(Long teacherId, Long vocabListId, CreateQuizRequest request) {
        // 1. Danh sách từ phải thuộc giáo viên này
        VocabList vocabList = vocabListRepository.findOwnedByTeacher(vocabListId, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh sách từ vựng"));

        // 2. Lấy các từ và sinh câu hỏi (QuizGenerationService không đụng DB, chỉ tính toán)
        List<VocabWord> words = loadWords(vocabList.getId());
        QuizGenerationService.GenerationResult result =
                quizGenerationService.generate(words, request.questionCount(), request.types());

        // 3. Lưu quiz
        Quiz quiz = quizRepository.save(new Quiz(vocabList.getId(), request.title().trim()));

        // 4. Lưu từng câu hỏi (position bắt đầu từ 1) và 4 đáp án của nó (position 0..3)
        List<QuestionTeacherView> savedQuestions = new ArrayList<>();
        int position = 1;
        for (GeneratedQuestion generated : result.questions()) {
            Question question = questionRepository.save(new Question(quiz.getId(), generated.vocabItemId(),
                    generated.type(), generated.prompt(), position));
            saveOptions(question.getId(), generated.options(), generated.correctIndex());

            savedQuestions.add(new QuestionTeacherView(question.getId(), position, question.getType(),
                    question.getPrompt(), generated.options(), generated.correctIndex()));
            position++;
        }

        // 5. Ghi nhật ký
        auditService.record(AuditAction.QUIZ_CREATED, AuditEntityType.QUIZ, quiz.getId(), teacherId, null,
                Map.of("title", quiz.getTitle(), "vocabListId", vocabList.getId(),
                        "questionCount", savedQuestions.size()));

        // 6. Trả về quiz kèm toàn bộ câu hỏi (một trang chứa tất cả)
        Page<QuestionTeacherView> allInOnePage = new PageImpl<>(savedQuestions,
                PageRequest.of(0, Math.max(savedQuestions.size(), 1)), savedQuestions.size());
        return toView(quiz, result.skippedWords(), PageResponse.of(allInOnePage, view -> view));
    }

    // ------------------------------------------------------------------
    // Xem quiz
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public QuizTeacherView getQuiz(Long teacherId, Long quizId, int page, int size) {
        // 1. Kiểm tra quyền
        Quiz quiz = findOwnedQuiz(teacherId, quizId);

        // 2. Lấy một trang câu hỏi theo thứ tự position
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "position"));
        Page<Question> questions = questionRepository.findByQuizId(quiz.getId(), pageable);

        // 3. Gắn đáp án cho các câu trong trang (QuestionLoader lấy bằng một query), đổi sang view giáo viên
        List<QuestionTeacherView> views = questionLoader.attachOptions(questions.getContent()).stream()
                .map(QuestionWithOptions::toTeacherView)
                .toList();
        PageResponse<QuestionTeacherView> questionPage = PageResponse.of(
                new PageImpl<>(views, questions.getPageable(), questions.getTotalElements()), view -> view);
        return toView(quiz, null, questionPage);
    }

    // ------------------------------------------------------------------
    // Sửa và xóa câu hỏi
    // ------------------------------------------------------------------

    @Transactional
    public QuestionTeacherView updateQuestion(Long teacherId, Long quizId, Long questionId,
                                              UpdateQuestionRequest request) {
        // 1. Kiểm tra quyền và câu hỏi thuộc đúng quiz này
        Quiz quiz = findOwnedQuiz(teacherId, quizId);
        Question question = findQuestionInQuiz(quiz.getId(), questionId);

        // 2. 4 đáp án phải khác nhau (@Valid đã kiểm tra đủ 4 đáp án và correctIndex 0..3)
        List<String> options = request.options().stream().map(String::trim).toList();
        checkOptionsAreDistinct(options);

        // 3. Chụp lại nội dung CŨ trước khi sửa, để ghi nhật ký "before"
        //    (chụp thành Map ngay bây giờ, vì đối tượng question sẽ bị sửa ở bước 4)
        QuestionWithOptions current = questionLoader.attachOptions(List.of(question)).getFirst();
        Map<String, Object> before = questionSnapshot(current.question().getPrompt(), current.options(),
                current.correctIndex());

        // 4. Cập nhật đề bài (Hibernate tự UPDATE khi commit)
        question.changePrompt(request.prompt().trim());

        // 5. Thay toàn bộ đáp án: xóa 4 đáp án cũ rồi thêm 4 đáp án mới.
        //    Đơn giản hơn sửa từng dòng, và tránh lỗi unique (question_id, content) khi giáo viên đổi chỗ 2 đáp án.
        questionOptionRepository.deleteAllOfQuestion(question.getId());
        saveOptions(question.getId(), options, request.correctIndex());

        // 6. Ghi nhật ký với cả nội dung trước và sau khi sửa
        auditService.record(AuditAction.QUESTION_UPDATED, AuditEntityType.QUESTION, question.getId(), teacherId,
                before,
                questionSnapshot(question.getPrompt(), options, request.correctIndex()));

        return new QuestionTeacherView(question.getId(), question.getPosition(), question.getType(),
                question.getPrompt(), options, request.correctIndex());
    }

    @Transactional
    public void deleteQuestion(Long teacherId, Long quizId, Long questionId) {
        // 1. Kiểm tra quyền và câu hỏi thuộc quiz
        Quiz quiz = findOwnedQuiz(teacherId, quizId);
        Question question = findQuestionInQuiz(quiz.getId(), questionId);
        int deletedPosition = question.getPosition();

        // 2. Ghi nhật ký trước khi xóa (sau khi xóa thì không còn dữ liệu để ghi)
        auditService.record(AuditAction.QUESTION_DELETED, AuditEntityType.QUESTION, question.getId(), teacherId,
                Map.of("quizId", quiz.getId(), "position", deletedPosition, "prompt", question.getPrompt()), null);

        // 3. Xóa câu hỏi. Đáp án bị DB xóa theo (khóa ngoại ON DELETE CASCADE).
        //    flush() để câu DELETE chạy ngay, trước khi đánh lại số thứ tự bên dưới.
        questionRepository.delete(question);
        questionRepository.flush();

        // 4. Đánh lại số thứ tự để vẫn liên tục: xóa câu 2 trong (1,2,3,4) => (1,2,3)
        //    Xem giải thích cách làm 2 bước trong QuestionRepository.
        questionRepository.moveFollowingQuestionsToNegative(quiz.getId(), deletedPosition);
        questionRepository.flipNegativePositions(quiz.getId());
    }

    // ------------------------------------------------------------------
    // Hàm phụ
    // ------------------------------------------------------------------

    /** Chỉ các trường cần cho nhật ký của một câu hỏi. */
    private Map<String, Object> questionSnapshot(String prompt, List<String> options, int correctIndex) {
        return Map.of("prompt", prompt, "options", options, "correctIndex", correctIndex);
    }

    private Quiz findOwnedQuiz(Long teacherId, Long quizId) {
        return quizRepository.findOwnedByTeacher(quizId, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy quiz"));
    }

    private Question findQuestionInQuiz(Long quizId, Long questionId) {
        return questionRepository.findByIdAndQuizId(questionId, quizId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy câu hỏi trong quiz này"));
    }

    private List<VocabWord> loadWords(Long vocabListId) {
        List<VocabWord> words = new ArrayList<>();
        for (VocabItem item : vocabItemRepository.findByVocabListIdOrderByIdAsc(vocabListId)) {
            words.add(new VocabWord(item.getId(), item.getWord(), item.getPartOfSpeech(),
                    item.getMeaning(), item.getExampleSentence()));
        }
        return words;
    }

    /** Lưu 4 đáp án; đáp án ở vị trí correctIndex được đánh dấu là đúng. */
    private void saveOptions(Long questionId, List<String> options, int correctIndex) {
        List<QuestionOption> entities = new ArrayList<>();
        for (int index = 0; index < options.size(); index++) {
            boolean isCorrect = (index == correctIndex);
            entities.add(new QuestionOption(questionId, options.get(index), isCorrect, index));
        }
        questionOptionRepository.saveAll(entities);
    }

    private void checkOptionsAreDistinct(List<String> options) {
        Set<String> seen = new HashSet<>();
        for (String option : options) {
            boolean isNew = seen.add(AnswerNormalizer.normalize(option));
            if (!isNew) {
                throw new ValidationException("Dữ liệu không hợp lệ",
                        List.of(new FieldErrorDetail("options", "4 đáp án phải khác nhau (không tính hoa thường và dấu)")));
            }
        }
    }

    private QuizTeacherView toView(Quiz quiz, Integer skippedWords, PageResponse<QuestionTeacherView> questions) {
        return new QuizTeacherView(quiz.getId(), quiz.getVocabListId(), quiz.getTitle(), quiz.getStatus(),
                quiz.getCreatedAt(), skippedWords, questions);
    }
}
