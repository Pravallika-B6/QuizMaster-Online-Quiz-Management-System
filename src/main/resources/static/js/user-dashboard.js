/**
 * User Dashboard script: loads user profile, available quiz categories, and past attempts.
 */
document.addEventListener('DOMContentLoaded', async () => {
    await Promise.all([
        loadUserProfile(),
        loadQuizCategories(),
        loadAttemptHistory()
    ]);
});

async function loadUserProfile() {
    try {
        const user = await apiRequest('/api/auth/me');
        document.getElementById('userWelcomeName').textContent = user.name;
        document.getElementById('userAttemptsCount').textContent = user.totalAttempts;
    } catch (err) {
        showAlert('userDashboardAlert', err.message || 'Unable to load user profile.');
    }
}

async function loadQuizCategories() {
    const grid = document.getElementById('categoriesGrid');
    try {
        const categories = await apiRequest('/api/categories');
        if (!categories.length) {
            grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No quiz categories available right now.</div>';
            return;
        }

        grid.innerHTML = categories.map(cat => {
            const hasQuestions = cat.questionCount > 0;
            return `
                <div class="col-md-6 col-lg-4">
                    <div class="card card-modern card-hover p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="badge bg-primary-subtle text-primary">${cat.questionCount} Questions</span>
                            <span class="small text-muted"><i class="bi bi-stopwatch me-1"></i>${Math.max(1, cat.questionCount)} min</span>
                        </div>
                        <h5 class="fw-bold mb-2">${escapeHtml(cat.categoryName)}</h5>
                        <p class="text-muted small flex-grow-1">${escapeHtml(cat.description || 'Challenge yourself with questions in this category.')}</p>
                        ${hasQuestions
                            ? `<a href="/quiz?categoryId=${cat.id}" class="btn btn-primary w-100 mt-2 fw-semibold">
                                   <i class="bi bi-play-fill me-1"></i>Start Quiz
                               </a>`
                            : `<button class="btn btn-secondary w-100 mt-2" disabled>No Questions Yet</button>`
                        }
                    </div>
                </div>
            `;
        }).join('');
    } catch (err) {
        grid.innerHTML = `<div class="col-12 text-center text-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function loadAttemptHistory() {
    const tbody = document.getElementById('attemptHistoryBody');
    try {
        const attempts = await apiRequest('/api/quiz/attempts');
        if (!attempts.length) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted py-4">You have not attempted any quizzes yet. Start one above!</td></tr>';
            return;
        }

        tbody.innerHTML = attempts.map(a => `
            <tr>
                <td class="fw-semibold">${escapeHtml(a.categoryName)}</td>
                <td>${a.totalQuestions}</td>
                <td class="text-success fw-semibold">${a.correctAnswers}</td>
                <td class="text-danger fw-semibold">${a.wrongAnswers}</td>
                <td><strong>${a.score}</strong> / ${a.totalQuestions}</td>
                <td>
                    <span class="badge ${a.percentage >= 50 ? 'bg-success' : 'bg-warning text-dark'}">
                        ${a.percentage.toFixed(1)}%
                    </span>
                </td>
                <td class="small text-muted">${formatDateTime(a.attemptedAt)}</td>
                <td class="text-end">
                    <a href="/result?attemptId=${a.attemptId}" class="btn btn-sm btn-outline-primary">
                        View Result
                    </a>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center text-danger">${escapeHtml(err.message)}</td></tr>`;
    }
}
