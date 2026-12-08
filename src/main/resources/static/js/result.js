/**
 * Result page script: loads saved QuizAttempt details from database (read-only).
 */
document.addEventListener('DOMContentLoaded', async () => {
    const params = new URLSearchParams(window.location.search);
    const attemptId = params.get('attemptId');

    if (!attemptId) {
        showAlert('resultAlert', 'No quiz attempt specified.', 'warning');
        return;
    }

    try {
        const result = await apiRequest(`/api/quiz/attempts/${attemptId}`);
        renderResult(result);
    } catch (err) {
        showAlert('resultAlert', err.message || 'Unable to load quiz result.');
    }
});

function renderResult(result) {
    document.getElementById('resultContent').classList.remove('d-none');
    document.getElementById('resultCategoryBadge').textContent = result.categoryName;
    document.getElementById('resultPercentage').textContent = `${result.percentage.toFixed(1)}%`;
    document.getElementById('performanceMessage').textContent = result.performanceMessage;

    document.getElementById('resTotal').textContent = result.totalQuestions;
    document.getElementById('resCorrect').textContent = result.correctAnswers;
    document.getElementById('resWrong').textContent = result.wrongAnswers;
    document.getElementById('resScore').textContent = `${result.score} / ${result.totalQuestions}`;
    document.getElementById('retakeQuizBtn').href = `/quiz?categoryId=${result.categoryId}`;

    const reviewList = document.getElementById('answerReviewList');
    reviewList.innerHTML = result.answers.map((ans, idx) => {
        const optionMap = {
            A: ans.optionA,
            B: ans.optionB,
            C: ans.optionC,
            D: ans.optionD
        };
        const selectedLabel = ans.selectedAnswer
            ? `${ans.selectedAnswer}. ${optionMap[ans.selectedAnswer] || ''}`
            : 'Not Answered';
        const correctLabel = `${ans.correctAnswer}. ${optionMap[ans.correctAnswer] || ''}`;

        return `
            <div class="p-3 rounded-3 border ${ans.correct ? 'border-success bg-success-subtle bg-opacity-25' : 'border-danger bg-danger-subtle bg-opacity-25'}">
                <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                    <div class="fw-bold">Q${idx + 1}. ${escapeHtml(ans.questionText)}</div>
                    <span class="badge ${ans.correct ? 'bg-success' : 'bg-danger'}">
                        ${ans.correct ? 'Correct' : 'Wrong'}
                    </span>
                </div>
                <div class="small">
                    <div><strong>Your Answer:</strong> ${escapeHtml(selectedLabel)}</div>
                    ${!ans.correct ? `<div class="text-success"><strong>Correct Answer:</strong> ${escapeHtml(correctLabel)}</div>` : ''}
                </div>
            </div>
        `;
    }).join('');
}
