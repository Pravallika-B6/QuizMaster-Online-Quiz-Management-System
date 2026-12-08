/**
 * Quiz page controller: loads category questions, runs countdown timer,
 * manages one-question-at-a-time navigation, and auto-submits when time expires.
 */
let quizQuestions = [];
let currentIndex = 0;
let userAnswers = {}; // { questionId: "A" | "B" | "C" | "D" }
let categoryId = null;
let timerInterval = null;
let remainingSeconds = 0;
let quizSubmitted = false;

document.addEventListener('DOMContentLoaded', async () => {
    const params = new URLSearchParams(window.location.search);
    categoryId = Number(params.get('categoryId'));

    if (!categoryId) {
        showAlert('quizAlert', 'No quiz category selected. Redirecting to dashboard...', 'warning');
        setTimeout(() => { window.location.href = '/user/dashboard'; }, 1500);
        return;
    }

    document.getElementById('prevBtn').addEventListener('click', () => goToQuestion(currentIndex - 1));
    document.getElementById('nextBtn').addEventListener('click', () => goToQuestion(currentIndex + 1));
    document.getElementById('submitQuizBtn').addEventListener('click', () => confirmAndSubmit(false));

    await loadQuizQuestions();
});

async function loadQuizQuestions() {
    try {
        quizQuestions = await apiRequest(`/api/quiz/${categoryId}/questions`);
        if (!quizQuestions.length) {
            showAlert('quizAlert', 'No questions found in this category.', 'warning');
            return;
        }

        document.getElementById('quizCategoryTitle').textContent = quizQuestions[0].categoryName;
        document.getElementById('quizContainer').classList.remove('d-none');

        // Allocate 60 seconds per question
        remainingSeconds = quizQuestions.length * 60;
        renderQuestion();
        renderNavigator();
        startCountdownTimer();
    } catch (err) {
        showAlert('quizAlert', err.message || 'Unable to load quiz questions.');
    }
}

function renderQuestion() {
    const q = quizQuestions[currentIndex];
    const total = quizQuestions.length;

    document.getElementById('questionProgressText').textContent = `Question ${currentIndex + 1} of ${total}`;
    const answeredCount = Object.keys(userAnswers).length;
    document.getElementById('answeredCountBadge').textContent = `${answeredCount} / ${total} Answered`;
    document.getElementById('quizProgressBar').style.width = `${((currentIndex + 1) / total) * 100}%`;
    document.getElementById('questionText').textContent = q.questionText;

    const options = [
        { key: 'A', text: q.optionA },
        { key: 'B', text: q.optionB },
        { key: 'C', text: q.optionC },
        { key: 'D', text: q.optionD }
    ];

    const selected = userAnswers[q.id];
    const optionsList = document.getElementById('optionsList');
    optionsList.innerHTML = options.map(opt => `
        <div class="option-card ${selected === opt.key ? 'selected' : ''}" onclick="selectOption(${q.id}, '${opt.key}')">
            <span class="option-letter">${opt.key}</span>
            <span class="flex-grow-1">${escapeHtml(opt.text)}</span>
            <input class="form-check-input ms-auto" type="radio" name="quizOption"
                   value="${opt.key}" ${selected === opt.key ? 'checked' : ''} ${quizSubmitted ? 'disabled' : ''}>
        </div>
    `).join('');

    document.getElementById('prevBtn').disabled = currentIndex === 0 || quizSubmitted;
    document.getElementById('nextBtn').disabled = currentIndex === total - 1 || quizSubmitted;
}

function selectOption(questionId, optionKey) {
    if (quizSubmitted) return;
    userAnswers[questionId] = optionKey;
    renderQuestion();
    renderNavigator();
}

function renderNavigator() {
    const grid = document.getElementById('questionNavGrid');
    grid.innerHTML = quizQuestions.map((q, idx) => {
        const isCurrent = idx === currentIndex;
        const isAnswered = Boolean(userAnswers[q.id]);
        let cls = 'nav-pill-btn';
        if (isAnswered) cls += ' answered';
        if (isCurrent) cls += ' current';
        return `<button type="button" class="${cls}" onclick="goToQuestion(${idx})" ${quizSubmitted ? 'disabled' : ''}>${idx + 1}</button>`;
    }).join('');
}

function goToQuestion(index) {
    if (quizSubmitted) return;
    if (index < 0 || index >= quizQuestions.length) return;
    currentIndex = index;
    renderQuestion();
    renderNavigator();
}

function startCountdownTimer() {
    updateTimerDisplay();
    timerInterval = setInterval(() => {
        remainingSeconds--;
        updateTimerDisplay();

        if (remainingSeconds <= 0) {
            clearInterval(timerInterval);
            confirmAndSubmit(true);
        }
    }, 1000);
}

function updateTimerDisplay() {
    const mins = Math.floor(Math.max(0, remainingSeconds) / 60);
    const secs = Math.max(0, remainingSeconds) % 60;
    const formatted = `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
    document.getElementById('timerDisplay').textContent = formatted;

    const badge = document.getElementById('timerBadge');
    if (remainingSeconds <= 30) {
        badge.classList.add('timer-warning');
    }
}

async function confirmAndSubmit(isAutoSubmit) {
    if (quizSubmitted) return;

    if (!isAutoSubmit) {
        const unanswered = quizQuestions.length - Object.keys(userAnswers).length;
        const msg = unanswered > 0
            ? `You still have ${unanswered} unanswered question(s). Are you sure you want to submit?`
            : 'Are you sure you want to submit your quiz? You cannot change answers afterward.';
        if (!confirm(msg)) return;
    }

    quizSubmitted = true;
    clearInterval(timerInterval);

    // Lock all controls so answers cannot be modified after submission
    document.getElementById('prevBtn').disabled = true;
    document.getElementById('nextBtn').disabled = true;
    const submitBtn = document.getElementById('submitQuizBtn');
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Submitting...';
    renderQuestion();
    renderNavigator();

    const payload = {
        categoryId: categoryId,
        answers: quizQuestions.map(q => ({
            questionId: q.id,
            selectedAnswer: userAnswers[q.id] || null
        }))
    };

    try {
        const result = await apiRequest('/api/quiz/submit', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        window.location.replace(`/result?attemptId=${result.attemptId}`);
    } catch (err) {
        quizSubmitted = false;
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="bi bi-check2-circle me-1"></i>Submit Quiz';
        showAlert('quizAlert', err.message || 'Failed to submit quiz.');
    }
}
