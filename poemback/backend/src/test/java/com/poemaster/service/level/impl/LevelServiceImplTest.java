package com.poemaster.service.level.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.level.*;
import com.poemaster.entity.level.LevelExam;
import com.poemaster.entity.level.QuestionBank;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.LevelExamMapper;
import com.poemaster.mapper.level.LevelTextbookMapper;
import com.poemaster.mapper.level.QuestionBankMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.level.WrongBookService;
import com.poemaster.service.level.strategy.InternationalQuestionStrategy;
import com.poemaster.service.level.strategy.ProfessionalQuestionStrategy;
import com.poemaster.service.poetry.AiReviewService;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LevelServiceImplTest {

    @Mock
    private LevelExamMapper levelExamMapper;
    @Mock
    private QuestionBankMapper questionBankMapper;
    @Mock
    private LevelTextbookMapper levelTextbookMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private RedisCacheHelper redisCacheHelper;
    @Mock
    private WrongBookService wrongBookService;
    @Mock
    private AiReviewService aiReviewService;
    @Mock
    private ProfessionalQuestionStrategy professionalStrategy;
    @Mock
    private InternationalQuestionStrategy internationalStrategy;

    private ObjectMapper objectMapper;
    private LevelServiceImpl levelService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        levelService = new LevelServiceImpl(
                levelExamMapper, questionBankMapper, levelTextbookMapper, userMapper,
                wrongBookService, redisCacheHelper, objectMapper, aiReviewService,
                professionalStrategy, internationalStrategy);
    }

    @Test
    void startExam_success() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setProfessionalLevel(1);

        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setLevel(2);
        q1.setLevelType("professional");
        q1.setQuestionType("choice");
        q1.setContent("题目1");
        q1.setOptions("A,B,C,D");
        q1.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(professionalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(100L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 2, "professional");

        assertNotNull(response);
        assertEquals(100L, response.getExamId());
        assertEquals(2, response.getLevel());
        assertEquals(10, response.getQuestions().size());
    }

    @Test
    void startExam_levelTooHigh_throws() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setProfessionalLevel(1);

        when(userMapper.selectById(1L)).thenReturn(user);

        assertThrows(BusinessException.class, () -> levelService.startExam(1L, 4, "professional"));
    }

    @Test
    void startExam_skipLevel_throws() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setProfessionalLevel(1);

        when(userMapper.selectById(1L)).thenReturn(user);

        assertThrows(BusinessException.class, () -> levelService.startExam(1L, 3, "professional"));
    }

    @Test
    void submitExam_passed() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setProfessionalLevel(1);

        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(100L);
            return 1;
        });

        ExamStartResponse start = levelService.startExam(1L, 2, "professional");

        LevelExam exam = new LevelExam();
        exam.setId(100L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(5);

        when(levelExamMapper.selectById(100L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:100:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:100:questions", QuestionBank.class))
                .thenReturn(List.of(q1));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "A"));

        ExamResultResponse result = levelService.submitExam(1L, 100L, submit);

        assertNotNull(result);
        assertTrue(result.getPassed());
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void startExam_international_success() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setInternationalLevel(1);

        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setLevel(2);
        q1.setLevelType("international");
        q1.setQuestionType("choice");
        q1.setContent("题目1");
        q1.setOptions("A,B,C,D");
        q1.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(internationalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(200L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 2, "international");

        assertNotNull(response);
        assertEquals(200L, response.getExamId());
        assertEquals(2, response.getLevel());
        assertEquals("international", response.getLevelType());
        assertEquals(10, response.getQuestions().size());
    }

    @Test
    void submitExam_international_passed() {
        User user = new User();
        user.setId(1L);
        user.setLevel(1);
        user.setInternationalLevel(1);

        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(200L);
            return 1;
        });

        ExamStartResponse start = levelService.startExam(1L, 2, "international");

        LevelExam exam = new LevelExam();
        exam.setId(200L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(7);

        when(levelExamMapper.selectById(200L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:200:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:200:questions", QuestionBank.class))
                .thenReturn(List.of(q1));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "A"));

        ExamResultResponse result = levelService.submitExam(1L, 200L, submit);

        assertNotNull(result);
        assertTrue(result.getPassed());
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void getProfile_success() {
        User user = new User();
        user.setId(1L);
        user.setLevel(2);
        user.setLevelType("professional");
        user.setProfessionalLevel(2);
        user.setInternationalLevel(1);
        user.setTotalPoints(100);

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectCount(any())).thenReturn(5L);

        LevelProfileResponse profile = levelService.getProfile(1L);

        assertNotNull(profile);
        assertEquals(2, profile.getCurrentLevel());
        assertEquals(2, profile.getProfessionalLevel());
        assertEquals(1, profile.getInternationalLevel());
        assertEquals(5, profile.getTotalExams());
    }

    @Test
    void startExam_dualVersionIndependent_success() {
        // 用户 professional L2 已通过，现在考 international L2 应该能成功
        User user = new User();
        user.setId(1L);
        user.setLevel(2);
        user.setLevelType("professional");
        user.setProfessionalLevel(2);
        user.setInternationalLevel(1);

        QuestionBank q1 = new QuestionBank();
        q1.setId(1L);
        q1.setLevel(2);
        q1.setLevelType("international");
        q1.setQuestionType("choice");
        q1.setContent("题目1");
        q1.setOptions("A,B,C,D");
        q1.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1, q1)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(300L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        // professional L2 已通过，考 international L2：internationalLevel=1，2==1+1 通过
        ExamStartResponse response = levelService.startExam(1L, 2, "international");

        assertNotNull(response);
        assertEquals(300L, response.getExamId());
    }

    @Test
    void evaluateMatch_correct() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("match");
        q.setAnswer("{\"0\":\"1\",\"1\":\"0\"}");

        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "{\"0\":\"1\",\"1\":\"0\"}"));

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(400L);
            return 1;
        });

        levelService.startExam(1L, 2, "international");

        LevelExam exam = new LevelExam();
        exam.setId(400L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(5);

        when(levelExamMapper.selectById(400L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:400:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:400:questions", QuestionBank.class))
                .thenReturn(List.of(q));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamResultResponse result = levelService.submitExam(1L, 400L, submit);
        assertTrue(result.getPassed());
    }

    @Test
    void evaluatePinyin_correct() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("pinyin");
        q.setAnswer("[\"chuáng\",\"qián\",\"míng\",\"yuè\"]");

        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "[\"chuáng\",\"qián\",\"míng\",\"yuè\"]"));

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(500L);
            return 1;
        });

        levelService.startExam(1L, 2, "international");

        LevelExam exam = new LevelExam();
        exam.setId(500L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(5);

        when(levelExamMapper.selectById(500L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:500:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:500:questions", QuestionBank.class))
                .thenReturn(List.of(q));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamResultResponse result = levelService.submitExam(1L, 500L, submit);
        assertTrue(result.getPassed());
    }

    @Test
    void evaluatePinyin_toneInsensitive_correct() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("pinyin");
        q.setAnswer("[\"chuáng\",\"qián\",\"míng\",\"yuè\"]");

        // 用户提交的拼音没有声调（或不同声调）
        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "[\"chuang\",\"qian\",\"ming\",\"yue\"]"));

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(600L);
            return 1;
        });

        levelService.startExam(1L, 2, "international");

        LevelExam exam = new LevelExam();
        exam.setId(600L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(5);

        when(levelExamMapper.selectById(600L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:600:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:600:questions", QuestionBank.class))
                .thenReturn(List.of(q));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamResultResponse result = levelService.submitExam(1L, 600L, submit);
        assertTrue(result.getPassed());
    }

    @Test
    void evaluateTranslation_correct() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("translation");
        q.setAnswer("[\"moonlight\",\"bed\",\"before\"]");

        ExamSubmitRequest submit = new ExamSubmitRequest();
        submit.setAnswers(Map.of(1L, "Moonlight before my bed"));

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(700L);
            return 1;
        });

        levelService.startExam(1L, 2, "international");

        LevelExam exam = new LevelExam();
        exam.setId(700L);
        exam.setUserId(1L);
        exam.setLevel(2);
        exam.setStatus("ONGOING");
        exam.setPassingScore(5);

        when(levelExamMapper.selectById(700L)).thenReturn(exam);
        when(redisCacheHelper.get("level:exam:700:user")).thenReturn("1");
        when(redisCacheHelper.getList("level:exam:700:questions", QuestionBank.class))
                .thenReturn(List.of(q));
        when(redisCacheHelper.delete(anyString())).thenReturn(true);

        ExamResultResponse result = levelService.submitExam(1L, 700L, submit);
        assertTrue(result.getPassed());
    }

    @Test
    void convertQuestion_jsonOptions_parsesCorrectly() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("match");
        q.setContent("连线题");
        q.setOptions("{\"left\":[\"李白\",\"杜甫\"],\"right\":[\"诗仙\",\"诗圣\"]}");

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(internationalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(800L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 2, "international");

        ExamQuestionResponse question = response.getQuestions().get(0);
        assertEquals("match", question.getQuestionType());
        assertEquals(List.of("李白", "杜甫"), question.getOptions());
        assertEquals(List.of("诗仙", "诗圣"), question.getExtraOptions());
    }

    @Test
    void convertQuestion_legacyCommaOptions_parsesCorrectly() {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("choice");
        q.setContent("选择题");
        q.setOptions("A,B,C,D");

        when(userMapper.selectById(1L)).thenReturn(createUser(1, 1));
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(List.of(q, q, q, q, q, q, q, q, q, q, q, q));
        when(professionalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(900L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 2, "professional");

        ExamQuestionResponse question = response.getQuestions().get(0);
        assertEquals("choice", question.getQuestionType());
        assertEquals(List.of("A", "B", "C", "D"), question.getOptions());
    }

    // ================== 新增专业版题型评分测试 ==================

    @Test
    void evaluateFillBlank_correct() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("fill_blank");
        q.setAnswer("疑是地上霜");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "疑是地上霜"));
        assertTrue(result);
    }

    @Test
    void evaluateFillBlank_punctuationIgnored() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("fill_blank");
        q.setAnswer("疑是地上霜");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "疑是，地上霜。"));
        assertTrue(result);
    }

    @Test
    void evaluateRecite_correct() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("recite");
        q.setAnswer("床前明月光疑是地上霜");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "床前明月光疑是地上霜"));
        assertTrue(result);
    }

    @Test
    void evaluateRecite_lengthMismatch() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("recite");
        q.setAnswer("床前明月光");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "床前明月光疑是地上霜"));
        assertFalse(result);
    }

    @Test
    void evaluateAppreciation_keywordCoverageAboveThreshold() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("appreciation");
        q.setAnswer("[\"意境\",\"比喻\",\"思乡\",\"孤独\",\"月光\"]");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "这首诗通过月光营造意境，运用比喻表达思乡之情和孤独感"));
        assertTrue(result);
    }

    @Test
    void evaluateAppreciation_keywordCoverageBelowThreshold() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("appreciation");
        q.setAnswer("[\"意境\",\"比喻\",\"思乡\",\"孤独\",\"月光\"]");

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "这是一首好诗"));
        assertFalse(result);
    }

    @Test
    void evaluateCreation_aiScoreAboveThreshold() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("creation");
        q.setContent("以春为主题写一首五言绝句");
        q.setAnswer("任意");

        com.poemaster.dto.poetry.AiReviewResult aiResult = new com.poemaster.dto.poetry.AiReviewResult();
        aiResult.setTotal(75);
        when(aiReviewService.review(q.getContent(), "春风又绿江南岸")).thenReturn(aiResult);

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "春风又绿江南岸"));
        assertTrue(result);
    }

    @Test
    void evaluateCreation_aiScoreBelowThreshold() throws Exception {
        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setQuestionType("creation");
        q.setContent("以春为主题写一首五言绝句");
        q.setAnswer("任意");

        com.poemaster.dto.poetry.AiReviewResult aiResult = new com.poemaster.dto.poetry.AiReviewResult();
        aiResult.setTotal(45);
        when(aiReviewService.review(q.getContent(), "春天的花开了")).thenReturn(aiResult);

        boolean result = invokeIsCorrectAnswer(q, Map.of(1L, "春天的花开了"));
        assertFalse(result);
    }

    private boolean invokeIsCorrectAnswer(QuestionBank q, Map<Long, String> answers) throws Exception {
        Method m = LevelServiceImpl.class.getDeclaredMethod("isCorrectAnswer", QuestionBank.class, Map.class);
        m.setAccessible(true);
        return (boolean) m.invoke(levelService, q, answers);
    }

    // ================== P10 留学生版 L4-L10 扩展测试 ==================

    @Test
    void startExam_international_l10_success() {
        User user = new User();
        user.setId(1L);
        user.setInternationalLevel(9);

        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setLevel(10);
        q.setLevelType("international");
        q.setQuestionType("translation");
        q.setContent("翻译题");
        q.setAnswer("[\"moonlight\"]");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q, q, q)
        );
        when(internationalStrategy.selectQuestions(any(), eq(10), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(1000L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 10, "international");

        assertNotNull(response);
        assertEquals(10, response.getLevel());
        assertEquals("international", response.getLevelType());
        assertEquals(10, response.getQuestions().size());
    }

    @Test
    void startExam_professional_l10_success() {
        User user = new User();
        user.setId(1L);
        user.setProfessionalLevel(9);

        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setLevel(10);
        q.setLevelType("professional");
        q.setQuestionType("creation");
        q.setContent("创作题");
        q.setAnswer("任意");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q, q, q)
        );
        when(professionalStrategy.selectQuestions(any(), eq(10), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(1001L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        ExamStartResponse response = levelService.startExam(1L, 10, "professional");

        assertNotNull(response);
        assertEquals(10, response.getLevel());
        assertEquals("professional", response.getLevelType());
    }

    @Test
    void startExam_usesCorrectStrategy_professional() {
        User user = new User();
        user.setId(1L);
        user.setProfessionalLevel(1);

        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setLevel(2);
        q.setLevelType("professional");
        q.setQuestionType("fill_blank");
        q.setContent("填空");
        q.setAnswer("答案");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q, q, q)
        );
        when(professionalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(1002L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        levelService.startExam(1L, 2, "professional");

        verify(professionalStrategy).selectQuestions(any(), eq(2), eq(10));
        verify(internationalStrategy, never()).selectQuestions(any(), anyInt(), anyInt());
    }

    @Test
    void startExam_usesCorrectStrategy_international() {
        User user = new User();
        user.setId(1L);
        user.setInternationalLevel(1);

        QuestionBank q = new QuestionBank();
        q.setId(1L);
        q.setLevel(2);
        q.setLevelType("international");
        q.setQuestionType("choice");
        q.setContent("选择");
        q.setOptions("A,B");
        q.setAnswer("A");

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectList(any())).thenReturn(List.of());
        when(questionBankMapper.selectList(any())).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q, q, q)
        );
        when(internationalStrategy.selectQuestions(any(), eq(2), eq(10))).thenReturn(
                List.of(q, q, q, q, q, q, q, q, q, q)
        );
        when(levelExamMapper.insert(any())).thenAnswer(inv -> {
            LevelExam exam = inv.getArgument(0);
            exam.setId(1003L);
            return 1;
        });
        doNothing().when(redisCacheHelper).setList(anyString(), any(), anyLong(), any());
        doNothing().when(redisCacheHelper).set(anyString(), anyString(), anyLong(), any());

        levelService.startExam(1L, 2, "international");

        verify(internationalStrategy).selectQuestions(any(), eq(2), eq(10));
        verify(professionalStrategy, never()).selectQuestions(any(), anyInt(), anyInt());
    }

    @Test
    void getProfile_internationalProgress_calculatedByLevel() {
        User user = new User();
        user.setId(1L);
        user.setLevelType("international");
        user.setInternationalLevel(5);
        user.setProfessionalLevel(2);
        user.setTotalPoints(200);

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectCount(any())).thenReturn(3L);

        LevelProfileResponse profile = levelService.getProfile(1L);

        assertNotNull(profile);
        assertEquals(5, profile.getCurrentLevel());
        assertEquals("international", profile.getLevelType());
        assertEquals(50, profile.getNextLevelProgress()); // 5/10 = 50%
    }

    @Test
    void getProfile_professionalProgress_calculatedByLevel() {
        User user = new User();
        user.setId(1L);
        user.setLevelType("professional");
        user.setProfessionalLevel(8);
        user.setInternationalLevel(3);
        user.setTotalPoints(500);

        when(userMapper.selectById(1L)).thenReturn(user);
        when(levelExamMapper.selectCount(any())).thenReturn(7L);

        LevelProfileResponse profile = levelService.getProfile(1L);

        assertNotNull(profile);
        assertEquals(8, profile.getCurrentLevel());
        assertEquals("professional", profile.getLevelType());
        assertEquals(80, profile.getNextLevelProgress()); // 8/10 = 80%
    }

    private User createUser(int level, int profLevel) {
        User user = new User();
        user.setId(1L);
        user.setLevel(level);
        user.setProfessionalLevel(profLevel);
        user.setInternationalLevel(1);
        return user;
    }
}
