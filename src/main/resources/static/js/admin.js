/**
 * Admin Dashboard controller script: stats, category CRUD, question CRUD, users, and results.
 */
let categoriesCache = [];
let questionsCache = [];
let questionModalInstance;
let categoryModalInstance;

document.addEventListener('DOMContentLoaded', async () => {
    questionModalInstance = new bootstrap.Modal(document.getElementById('questionModal'));
    categoryModalInstance = new bootstrap.Modal(document.getElementById('categoryModal'));

    document.getElementById('openAddQuestionBtn').addEventListener('click', openAddQuestionModal);
    document.getElementById('openAddCategoryBtn').addEventListener('click', openAddCategoryModal);
    document.getElementById('filterCategorySelect').addEventListener('change', loadQuestions);
    document.getElementById('questionForm').addEventListener('submit', saveQuestion);
    document.getElementById('categoryForm').addEventListener('submit', saveCategory);

    await loadProfile();
    await refreshAllAdminData();
});

async function loadProfile() {
    try {
        const me = await apiRequest('/api/auth/me');
        document.getElementById('adminNameBadge').textContent = `${me.name} (${me.email})`;
    } catch (_) {
        // Ignore if session check fails
    }
}

async function refreshAllAdminData() {
    await Promise.all([
        loadStats(),
        loadCategories(),
        loadQuestions(),
        loadUsers(),
        loadResults()
    ]);
}

async function loadStats() {
    const stats = await apiRequest('/api/admin/stats');
    document.getElementById('statUsers').textContent = stats.totalUsers;
    document.getElementById('statCategories').textContent = stats.totalCategories;
    document.getElementById('statQuestions').textContent = stats.totalQuestions;
    document.getElementById('statAttempts').textContent = stats.totalAttempts;
}

async function loadCategories() {
    categoriesCache = await apiRequest('/api/categories');

    // Update filter dropdown & question modal category dropdown
    const filterSelect = document.getElementById('filterCategorySelect');
    const selectedFilter = filterSelect.value;
    filterSelect.innerHTML = '<option value="">All Categories</option>' +
        categoriesCache.map(c => `<option value="${c.id}">${escapeHtml(c.categoryName)}</option>`).join('');
    filterSelect.value = selectedFilter;

    const qCategorySelect = document.getElementById('qCategoryId');
    qCategorySelect.innerHTML = categoriesCache.length
        ? categoriesCache.map(c => `<option value="${c.id}">${escapeHtml(c.categoryName)}</option>`).join('')
        : '<option value="">No categories available</option>';

    const tbody = document.getElementById('categoriesTableBody');
    if (!categoriesCache.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">No categories found.</td></tr>';
        return;
    }

    tbody.innerHTML = categoriesCache.map(cat => `
        <tr>
            <td>${cat.id}</td>
            <td class="fw-semibold">${escapeHtml(cat.categoryName)}</td>
            <td class="text-muted small">${escapeHtml(cat.description || '-')}</td>
            <td><span class="badge bg-primary-subtle text-primary">${cat.questionCount}</span></td>
            <td class="text-end">
                <button class="btn btn-sm btn-outline-primary me-1" onclick="openEditCategoryModal(${cat.id})">
                    <i class="bi bi-pencil"></i> Edit
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteCategory(${cat.id})">
                    <i class="bi bi-trash"></i> Delete
                </button>
            </td>
        </tr>
    `).join('');
}

async function loadQuestions() {
    const filterId = document.getElementById('filterCategorySelect').value;
    const url = filterId ? `/api/admin/questions?categoryId=${filterId}` : '/api/admin/questions';
    questionsCache = await apiRequest(url);

    const tbody = document.getElementById('questionsTableBody');
    if (!questionsCache.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">No questions found.</td></tr>';
        return;
    }

    tbody.innerHTML = questionsCache.map(q => `
        <tr>
            <td>${q.id}</td>
            <td><span class="badge bg-secondary-subtle text-dark">${escapeHtml(q.categoryName)}</span></td>
            <td>
                <div class="fw-semibold">${escapeHtml(q.questionText)}</div>
                <div class="small text-muted mt-1">
                    A: ${escapeHtml(q.optionA)} | B: ${escapeHtml(q.optionB)} |
                    C: ${escapeHtml(q.optionC)} | D: ${escapeHtml(q.optionD)}
                </div>
            </td>
            <td><span class="badge bg-success">${escapeHtml(q.correctAnswer)}</span></td>
            <td class="text-end text-nowrap">
                <button class="btn btn-sm btn-outline-primary me-1" onclick="openEditQuestionModal(${q.id})">
                    <i class="bi bi-pencil"></i> Edit
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteQuestion(${q.id})">
                    <i class="bi bi-trash"></i> Delete
                </button>
            </td>
        </tr>
    `).join('');
}

async function loadUsers() {
    const users = await apiRequest('/api/admin/users');
    const tbody = document.getElementById('usersTableBody');
    if (!users.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">No users found.</td></tr>';
        return;
    }

    tbody.innerHTML = users.map(u => `
        <tr>
            <td>${u.id}</td>
            <td class="fw-semibold">${escapeHtml(u.name)}</td>
            <td>${escapeHtml(u.email)}</td>
            <td>
                <span class="badge ${u.role === 'ROLE_ADMIN' ? 'bg-danger' : 'bg-primary'}">
                    ${u.role === 'ROLE_ADMIN' ? 'Admin' : 'Student'}
                </span>
            </td>
            <td>${u.totalAttempts}</td>
        </tr>
    `).join('');
}

async function loadResults() {
    const results = await apiRequest('/api/admin/results');
    const tbody = document.getElementById('resultsTableBody');
    if (!results.length) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No quiz attempts recorded yet.</td></tr>';
        return;
    }

    tbody.innerHTML = results.map(r => `
        <tr>
            <td>#${r.attemptId}</td>
            <td>
                <div class="fw-semibold">${escapeHtml(r.userName)}</div>
                <div class="small text-muted">${escapeHtml(r.userEmail)}</div>
            </td>
            <td>${escapeHtml(r.categoryName)}</td>
            <td><strong>${r.score}</strong> / ${r.totalQuestions}</td>
            <td>
                <span class="badge ${r.percentage >= 50 ? 'bg-success' : 'bg-warning text-dark'}">
                    ${r.percentage.toFixed(1)}%
                </span>
            </td>
            <td class="small text-muted">${formatDateTime(r.attemptedAt)}</td>
            <td class="text-end">
                <a href="/result?attemptId=${r.attemptId}" class="btn btn-sm btn-outline-primary">View Details</a>
            </td>
        </tr>
    `).join('');
}

function openAddQuestionModal() {
    if (!categoriesCache.length) {
        showAlert('adminAlert', 'Please create at least one category before adding a question.', 'warning');
        return;
    }
    document.getElementById('questionModalTitle').textContent = 'Add New Question';
    document.getElementById('questionId').value = '';
    document.getElementById('questionModalAlert').innerHTML = '';
    document.getElementById('questionForm').reset();
    questionModalInstance.show();
}

function openEditQuestionModal(id) {
    const q = questionsCache.find(item => item.id === id);
    if (!q) return;

    document.getElementById('questionModalTitle').textContent = 'Edit Question';
    document.getElementById('questionId').value = q.id;
    document.getElementById('qCategoryId').value = q.categoryId;
    document.getElementById('qText').value = q.questionText;
    document.getElementById('qOptionA').value = q.optionA;
    document.getElementById('qOptionB').value = q.optionB;
    document.getElementById('qOptionC').value = q.optionC;
    document.getElementById('qOptionD').value = q.optionD;
    document.getElementById('qCorrectAnswer').value = q.correctAnswer;
    document.getElementById('questionModalAlert').innerHTML = '';
    questionModalInstance.show();
}

async function saveQuestion(e) {
    e.preventDefault();
    const id = document.getElementById('questionId').value;
    const payload = {
        categoryId: Number(document.getElementById('qCategoryId').value),
        questionText: document.getElementById('qText').value.trim(),
        optionA: document.getElementById('qOptionA').value.trim(),
        optionB: document.getElementById('qOptionB').value.trim(),
        optionC: document.getElementById('qOptionC').value.trim(),
        optionD: document.getElementById('qOptionD').value.trim(),
        correctAnswer: document.getElementById('qCorrectAnswer').value
    };

    try {
        if (id) {
            await apiRequest(`/api/admin/questions/${id}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showAlert('adminAlert', 'Question updated successfully.', 'success');
        } else {
            await apiRequest('/api/admin/questions', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showAlert('adminAlert', 'New question added successfully.', 'success');
        }
        questionModalInstance.hide();
        await refreshAllAdminData();
    } catch (err) {
        showAlert('questionModalAlert', err.message || 'Failed to save question.');
    }
}

async function deleteQuestion(id) {
    if (!confirm('Are you sure you want to delete this question?')) return;
    try {
        await apiRequest(`/api/admin/questions/${id}`, { method: 'DELETE' });
        showAlert('adminAlert', 'Question deleted successfully.', 'success');
        await refreshAllAdminData();
    } catch (err) {
        showAlert('adminAlert', err.message || 'Failed to delete question.');
    }
}

function openAddCategoryModal() {
    document.getElementById('categoryModalTitle').textContent = 'Add New Category';
    document.getElementById('catId').value = '';
    document.getElementById('categoryModalAlert').innerHTML = '';
    document.getElementById('categoryForm').reset();
    categoryModalInstance.show();
}

function openEditCategoryModal(id) {
    const cat = categoriesCache.find(c => c.id === id);
    if (!cat) return;

    document.getElementById('categoryModalTitle').textContent = 'Edit Category';
    document.getElementById('catId').value = cat.id;
    document.getElementById('catName').value = cat.categoryName;
    document.getElementById('catDesc').value = cat.description || '';
    document.getElementById('categoryModalAlert').innerHTML = '';
    categoryModalInstance.show();
}

async function saveCategory(e) {
    e.preventDefault();
    const id = document.getElementById('catId').value;
    const payload = {
        categoryName: document.getElementById('catName').value.trim(),
        description: document.getElementById('catDesc').value.trim()
    };

    try {
        if (id) {
            await apiRequest(`/api/admin/categories/${id}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showAlert('adminAlert', 'Category updated successfully.', 'success');
        } else {
            await apiRequest('/api/admin/categories', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showAlert('adminAlert', 'Category created successfully.', 'success');
        }
        categoryModalInstance.hide();
        await refreshAllAdminData();
    } catch (err) {
        showAlert('categoryModalAlert', err.message || 'Failed to save category.');
    }
}

async function deleteCategory(id) {
    if (!confirm('Are you sure you want to delete this category?')) return;
    try {
        await apiRequest(`/api/admin/categories/${id}`, { method: 'DELETE' });
        showAlert('adminAlert', 'Category deleted successfully.', 'success');
        await refreshAllAdminData();
    } catch (err) {
        showAlert('adminAlert', err.message || 'Failed to delete category.');
    }
}
