package com.exam.web;

/**
 * Embedded Single Page Application (SPA) providing an elegant, responsive UI for the Online Examination System.
 * Operates completely offline without requiring any internet access or external CDN.
 */
public final class WebPage {
    private WebPage() {}

    public static final String HTML_CONTENT = """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>ParikshaPro — Online Examination System</title>
  <style>
    :root {
      --primary: #2563eb;
      --primary-hover: #1d4ed8;
      --success: #16a34a;
      --danger: #dc2626;
      --warning: #d97706;
      --bg: #0f172a;
      --card-bg: #1e293b;
      --card-border: #334155;
      --text: #f8fafc;
      --text-muted: #94a3b8;
      --input-bg: #0f172a;
    }
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; }
    body { background-color: var(--bg); color: var(--text); min-height: 100vh; display: flex; flex-direction: column; }
    
    header { background: rgba(30, 41, 59, 0.9); backdrop-filter: blur(8px); border-bottom: 1px solid var(--card-border); padding: 1rem 2rem; display: flex; justify-content: space-between; align-items: center; position: sticky; top: 0; z-index: 50; }
    .brand { display: flex; align-items: center; gap: 0.75rem; font-size: 1.25rem; font-weight: 700; color: #60a5fa; }
    .brand span { color: #f8fafc; font-size: 0.9rem; font-weight: 400; opacity: 0.7; }
    .nav-actions { display: flex; align-items: center; gap: 1rem; }
    .user-pill { background: #334155; padding: 0.35rem 0.85rem; border-radius: 9999px; font-size: 0.85rem; display: flex; align-items: center; gap: 0.5rem; }
    .role-tag { font-size: 0.7rem; font-weight: 700; text-transform: uppercase; padding: 0.15rem 0.45rem; border-radius: 4px; }
    .role-admin { background: #7c3aed; color: #fff; }
    .role-student { background: #0284c7; color: #fff; }

    main { flex: 1; padding: 2rem; max-width: 1200px; margin: 0 auto; width: 100%; }

    .btn { padding: 0.6rem 1.2rem; border-radius: 8px; border: none; font-size: 0.9rem; font-weight: 600; cursor: pointer; transition: all 0.2s; display: inline-flex; align-items: center; gap: 0.5rem; text-decoration: none; }
    .btn-primary { background: var(--primary); color: #fff; }
    .btn-primary:hover { background: var(--primary-hover); }
    .btn-secondary { background: #334155; color: #f8fafc; }
    .btn-secondary:hover { background: #475569; }
    .btn-success { background: var(--success); color: #fff; }
    .btn-danger { background: var(--danger); color: #fff; }
    .btn-sm { padding: 0.35rem 0.75rem; font-size: 0.8rem; border-radius: 6px; }

    .card { background: var(--card-bg); border: 1px solid var(--card-border); border-radius: 12px; padding: 1.5rem; margin-bottom: 1.5rem; }
    .card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.25rem; }
    .card-title { font-size: 1.2rem; font-weight: 700; }

    /* Auth screen */
    .auth-container { max-width: 480px; margin: 3rem auto; }
    .auth-tabs { display: flex; gap: 0.5rem; margin-bottom: 1.5rem; }
    .auth-tab { flex: 1; text-align: center; padding: 0.75rem; border-radius: 8px; cursor: pointer; background: #334155; font-weight: 600; }
    .auth-tab.active { background: var(--primary); color: #fff; }
    
    .form-group { margin-bottom: 1.1rem; }
    .form-group label { display: block; font-size: 0.85rem; font-weight: 500; margin-bottom: 0.4rem; color: var(--text-muted); }
    .form-control { width: 100%; padding: 0.65rem 0.85rem; background: var(--input-bg); border: 1px solid var(--card-border); border-radius: 8px; color: #fff; font-size: 0.95rem; }
    .form-control:focus { outline: none; border-color: var(--primary); }

    .quick-logins { display: flex; gap: 0.5rem; margin-top: 1rem; padding-top: 1rem; border-top: 1px solid var(--card-border); }

    /* Stats Grid */
    .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem; margin-bottom: 1.5rem; }
    .stat-card { background: #1e293b; border: 1px solid var(--card-border); border-radius: 10px; padding: 1.25rem; }
    .stat-val { font-size: 1.8rem; font-weight: 800; color: #60a5fa; margin-bottom: 0.25rem; }
    .stat-label { font-size: 0.85rem; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }

    /* Tables */
    .table-container { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; text-align: left; font-size: 0.9rem; }
    th { padding: 0.75rem 1rem; background: #0f172a; color: var(--text-muted); font-weight: 600; border-bottom: 1px solid var(--card-border); }
    td { padding: 0.85rem 1rem; border-bottom: 1px solid var(--card-border); }
    tr:hover td { background: rgba(51, 65, 85, 0.4); }

    /* Exam cards */
    .subject-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 1.25rem; }
    .subject-card { background: #1e293b; border: 1px solid var(--card-border); border-radius: 12px; padding: 1.5rem; display: flex; flex-direction: column; justify-content: space-between; }
    .subject-title { font-size: 1.25rem; font-weight: 700; margin-bottom: 0.5rem; color: #38bdf8; }
    .subject-meta { color: var(--text-muted); font-size: 0.85rem; margin-bottom: 1.25rem; }

    /* Timer HUD */
    .timer-hud { background: #0f172a; border: 2px solid var(--card-border); border-radius: 12px; padding: 1rem 1.5rem; display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; position: sticky; top: 80px; z-index: 40; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.5); }
    .timer-clock { font-size: 2rem; font-weight: 800; font-family: monospace; letter-spacing: 2px; }
    .timer-normal { color: #4ade80; }
    .timer-warn { color: #facc15; }
    .timer-danger { color: #f87171; animation: pulse 1s infinite; }
    @keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }

    /* Question Card in Exam */
    .q-box { background: #1e293b; border: 1px solid var(--card-border); border-radius: 12px; padding: 1.75rem; margin-bottom: 1.5rem; }
    .q-header { display: flex; justify-content: space-between; color: var(--text-muted); font-size: 0.9rem; margin-bottom: 1rem; }
    .q-text { font-size: 1.15rem; font-weight: 600; line-height: 1.5; margin-bottom: 1.5rem; }
    .opt-list { display: flex; flex-direction: column; gap: 0.75rem; }
    .opt-item { background: #0f172a; border: 2px solid var(--card-border); border-radius: 8px; padding: 1rem; cursor: pointer; transition: all 0.2s; display: flex; align-items: center; gap: 0.75rem; }
    .opt-item:hover { border-color: #64748b; }
    .opt-item.selected { border-color: var(--primary); background: rgba(37, 99, 235, 0.15); }
    .opt-radio { width: 18px; height: 18px; accent-color: var(--primary); }

    /* Scorecard */
    .badge { padding: 0.25rem 0.6rem; border-radius: 6px; font-size: 0.75rem; font-weight: 700; }
    .badge-pass { background: rgba(22, 163, 74, 0.2); color: #4ade80; border: 1px solid #16a34a; }
    .badge-fail { background: rgba(220, 38, 38, 0.2); color: #f87171; border: 1px solid #dc2626; }

    /* Modal */
    .modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.75); display: flex; align-items: center; justify-content: center; z-index: 100; backdrop-filter: blur(4px); }
    .modal-content { background: var(--card-bg); border: 1px solid var(--card-border); border-radius: 14px; width: 95%; max-width: 650px; max-height: 90vh; overflow-y: auto; padding: 2rem; position: relative; }
    .modal-close { position: absolute; top: 1.25rem; right: 1.25rem; background: none; border: none; font-size: 1.5rem; color: var(--text-muted); cursor: pointer; }

    .nav-tabs { display: flex; gap: 0.75rem; margin-bottom: 1.5rem; border-bottom: 1px solid var(--card-border); padding-bottom: 0.75rem; }
    .nav-tab { padding: 0.5rem 1rem; border-radius: 6px; cursor: pointer; font-size: 0.95rem; font-weight: 600; color: var(--text-muted); }
    .nav-tab.active { background: #334155; color: #fff; }

    .hidden { display: none !important; }
  </style>
</head>
<body>

  <header>
    <div class="brand">
      🎓 ParikshaPro
      <span>Online Examination System • Java 17+</span>
    </div>
    <div class="nav-actions">
      <div id="userInfo" class="user-pill hidden">
        <span id="userRoleBadge" class="role-tag"></span>
        <span id="userNameDisplay"></span>
      </div>
      <button id="logoutBtn" class="btn btn-secondary btn-sm hidden" onclick="logout()">Logout</button>
    </div>
  </header>

  <main>
    <!-- AUTH VIEW -->
    <div id="authView" class="auth-container">
      <div class="card">
        <div class="auth-tabs">
          <div class="auth-tab active" id="tabLogin" onclick="switchAuthTab('login')">Sign In</div>
          <div class="auth-tab" id="tabRegister" onclick="switchAuthTab('register')">Register Candidate</div>
        </div>

        <!-- Login Form -->
        <form id="loginForm" onsubmit="handleLogin(event)">
          <div class="form-group">
            <label>Username</label>
            <input type="text" id="loginUsername" class="form-control" required placeholder="admin or student1">
          </div>
          <div class="form-group">
            <label>Password</label>
            <input type="password" id="loginPassword" class="form-control" required placeholder="••••••••">
          </div>
          <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In</button>
          
          <div class="quick-logins">
            <button type="button" class="btn btn-secondary btn-sm" style="flex:1;" onclick="fillLogin('admin', 'admin123')">Login as Admin</button>
            <button type="button" class="btn btn-secondary btn-sm" style="flex:1;" onclick="fillLogin('student1', 'student123')">Login as Student</button>
          </div>
        </form>

        <!-- Register Form -->
        <form id="registerForm" class="hidden" onsubmit="handleRegister(event)">
          <div class="form-group">
            <label>Username</label>
            <input type="text" id="regUsername" class="form-control" required placeholder="e.g. john_doe">
          </div>
          <div class="form-group">
            <label>Password (min 4 characters)</label>
            <input type="password" id="regPassword" class="form-control" required minlength="4">
          </div>
          <div class="form-group">
            <label>Full Name</label>
            <input type="text" id="regFullName" class="form-control" required placeholder="e.g. John Doe">
          </div>
          <div class="form-group">
            <label>Email Address</label>
            <input type="email" id="regEmail" class="form-control" required placeholder="john@university.edu">
          </div>
          <div class="form-group">
            <label>Student ID / Roll No</label>
            <input type="text" id="regStudentId" class="form-control" required placeholder="STU-2026-999">
          </div>
          <div class="form-group">
            <label>Major / Stream</label>
            <input type="text" id="regMajor" class="form-control" required placeholder="Computer Science">
          </div>
          <button type="submit" class="btn btn-success" style="width: 100%;">Complete Registration</button>
        </form>
      </div>
    </div>

    <!-- STUDENT DASHBOARD -->
    <div id="studentView" class="hidden">
      <div class="nav-tabs">
        <div class="nav-tab active" id="tabStudentExams" onclick="switchStudentTab('exams')">Take Exam</div>
        <div class="nav-tab" id="tabStudentHistory" onclick="switchStudentTab('history')">Exam History</div>
        <div class="nav-tab" id="tabStudentProfile" onclick="switchStudentTab('profile')">My Profile</div>
      </div>

      <!-- Exams Section -->
      <div id="studentExamsSec">
        <div class="card">
          <div class="card-header">
            <div>
              <div class="card-title">Available Examination Subjects</div>
              <div style="color: var(--text-muted); font-size: 0.85rem; margin-top: 0.25rem;">Select a subject and configure your timer duration to begin.</div>
            </div>
          </div>
          <div id="subjectGrid" class="subject-grid"></div>
        </div>
      </div>

      <!-- History Section -->
      <div id="studentHistorySec" class="hidden">
        <div class="card">
          <div class="card-header">
            <div class="card-title">My Past Examination Results</div>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>Result ID</th>
                  <th>Subject</th>
                  <th>Score</th>
                  <th>Percentage</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody id="studentHistoryTbody"></tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Profile Section -->
      <div id="studentProfileSec" class="hidden">
        <div class="card" style="max-width: 600px;">
          <div class="card-title" style="margin-bottom: 1.25rem;">Candidate Profile</div>
          <form onsubmit="handleUpdateProfile(event)">
            <div class="form-group">
              <label>Full Name</label>
              <input type="text" id="profFullName" class="form-control" required>
            </div>
            <div class="form-group">
              <label>Email Address</label>
              <input type="email" id="profEmail" class="form-control" required>
            </div>
            <div class="form-group">
              <label>Major / Stream</label>
              <input type="text" id="profMajor" class="form-control" required>
            </div>
            <button type="submit" class="btn btn-primary">Save Profile Changes</button>
          </form>

          <hr style="border-color: var(--card-border); margin: 2rem 0;">

          <div class="card-title" style="margin-bottom: 1.25rem;">Change Password</div>
          <form onsubmit="handleChangePassword(event)">
            <div class="form-group">
              <label>Current Password</label>
              <input type="password" id="pwdOld" class="form-control" required>
            </div>
            <div class="form-group">
              <label>New Password (min 4 chars)</label>
              <input type="password" id="pwdNew" class="form-control" required minlength="4">
            </div>
            <button type="submit" class="btn btn-secondary">Update Password</button>
          </form>
        </div>
      </div>
    </div>

    <!-- ACTIVE EXAM ROOM -->
    <div id="examRoomView" class="hidden">
      <div class="timer-hud">
        <div>
          <div style="font-size: 0.8rem; color: var(--text-muted); text-transform: uppercase;">Examination Subject</div>
          <div id="examSubjectTitle" style="font-size: 1.25rem; font-weight: 700; color: #38bdf8;"></div>
        </div>
        <div style="text-align: right;">
          <div style="font-size: 0.8rem; color: var(--text-muted); text-transform: uppercase;">Time Remaining</div>
          <div id="examTimerDisplay" class="timer-clock timer-normal">00:00</div>
        </div>
      </div>

      <div class="q-box">
        <div class="q-header">
          <span id="qCounter">Question 1 of 5</span>
          <span id="qMarksBadge">1 Mark</span>
        </div>
        <div id="qText" class="q-text"></div>
        <div id="qOptionsList" class="opt-list"></div>
      </div>

      <div style="display: flex; justify-content: space-between; align-items: center;">
        <button id="prevQBtn" class="btn btn-secondary" onclick="prevQuestion()">Previous</button>
        <div style="display: flex; gap: 0.75rem;">
          <button class="btn btn-secondary" onclick="clearChoice()">Clear Choice</button>
          <button id="nextQBtn" class="btn btn-primary" onclick="nextQuestion()">Next Question</button>
          <button class="btn btn-success" onclick="confirmSubmitExam()">Submit Examination</button>
        </div>
      </div>
    </div>

    <!-- ADMIN DASHBOARD -->
    <div id="adminView" class="hidden">
      <div class="stats-grid">
        <div class="stat-card">
          <div id="statTotalQ" class="stat-val">0</div>
          <div class="stat-label">Total MCQs</div>
        </div>
        <div class="stat-card">
          <div id="statTotalStudents" class="stat-val">0</div>
          <div class="stat-label">Registered Students</div>
        </div>
        <div class="stat-card">
          <div id="statTotalExams" class="stat-val">0</div>
          <div class="stat-label">Exams Completed</div>
        </div>
        <div class="stat-card">
          <div id="statPassRate" class="stat-val">0%</div>
          <div class="stat-label">Average Pass Rate</div>
        </div>
      </div>

      <div class="nav-tabs">
        <div class="nav-tab active" id="tabAdminQuestions" onclick="switchAdminTab('questions')">MCQ Question Bank</div>
        <div class="nav-tab" id="tabAdminStudents" onclick="switchAdminTab('students')">Students Directory</div>
        <div class="nav-tab" id="tabAdminResults" onclick="switchAdminTab('results')">All Examination Results</div>
      </div>

      <!-- Admin Questions Section -->
      <div id="adminQuestionsSec">
        <div class="card">
          <div class="card-header">
            <div class="card-title">Manage Multiple-Choice Questions</div>
            <button class="btn btn-primary btn-sm" onclick="openAddQuestionModal()">+ Add New MCQ</button>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Subject</th>
                  <th>Question</th>
                  <th>Correct Answer</th>
                  <th>Marks</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody id="adminQuestionsTbody"></tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Admin Students Section -->
      <div id="adminStudentsSec" class="hidden">
        <div class="card">
          <div class="card-header">
            <div class="card-title">Registered Candidates</div>
            <button class="btn btn-primary btn-sm" onclick="openAddStudentModal()">+ Register Candidate</button>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>Roll / Student ID</th>
                  <th>Username</th>
                  <th>Full Name</th>
                  <th>Email</th>
                  <th>Major</th>
                </tr>
              </thead>
              <tbody id="adminStudentsTbody"></tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- Admin Results Section -->
      <div id="adminResultsSec" class="hidden">
        <div class="card">
          <div class="card-header">
            <div class="card-title">All Candidate Examination Submissions</div>
          </div>
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>Result ID</th>
                  <th>Candidate</th>
                  <th>Subject</th>
                  <th>Score</th>
                  <th>Percent</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody id="adminResultsTbody"></tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </main>

  <!-- MODALS -->

  <!-- Start Exam Duration Modal -->
  <div id="startExamModal" class="modal-overlay hidden">
    <div class="modal-content">
      <button class="modal-close" onclick="closeModal('startExamModal')">&times;</button>
      <div class="card-title" id="modalSubjectTitle" style="margin-bottom: 0.5rem;">Configure Exam</div>
      <div style="color: var(--text-muted); font-size: 0.85rem; margin-bottom: 1.5rem;">Choose your countdown duration before launching the test.</div>
      
      <div class="form-group">
        <label>Exam Duration Mode</label>
        <select id="examDurationSelect" class="form-control" onchange="toggleCustomDuration(this.value)">
          <option value="60">Fast Mode — 60 Seconds (1 Minute)</option>
          <option value="120" selected>Standard Mode — 120 Seconds (2 Minutes)</option>
          <option value="custom">Custom Duration</option>
        </select>
      </div>

      <div id="customDurationGroup" class="form-group hidden">
        <label>Custom Seconds (5 to 600)</label>
        <input type="number" id="customDurationInput" class="form-control" value="30" min="5" max="600">
      </div>

      <div style="display: flex; justify-content: flex-end; gap: 0.75rem; margin-top: 1.5rem;">
        <button class="btn btn-secondary" onclick="closeModal('startExamModal')">Cancel</button>
        <button class="btn btn-primary" onclick="launchExam()">Begin Timed Examination</button>
      </div>
    </div>
  </div>

  <!-- Scorecard Modal -->
  <div id="scorecardModal" class="modal-overlay hidden">
    <div class="modal-content" style="max-width: 750px;">
      <button class="modal-close" onclick="closeModal('scorecardModal')">&times;</button>
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem;">
        <div>
          <div class="card-title">Examination Scorecard</div>
          <div id="scCandidateMeta" style="color: var(--text-muted); font-size: 0.85rem;"></div>
        </div>
        <span id="scPassBadge" class="badge"></span>
      </div>

      <div class="stats-grid" style="grid-template-columns: repeat(3, 1fr); margin-bottom: 1.5rem;">
        <div class="stat-card" style="text-align: center;">
          <div id="scScoreVal" class="stat-val">0 / 0</div>
          <div class="stat-label">Marks Scored</div>
        </div>
        <div class="stat-card" style="text-align: center;">
          <div id="scPercentVal" class="stat-val">0%</div>
          <div class="stat-label">Percentage</div>
        </div>
        <div class="stat-card" style="text-align: center;">
          <div id="scTimeVal" class="stat-val">0s</div>
          <div class="stat-label">Time Taken</div>
        </div>
      </div>

      <div id="scSubmissionReason" style="font-size: 0.85rem; padding: 0.75rem 1rem; border-radius: 8px; margin-bottom: 1.5rem; background: #0f172a; border: 1px solid var(--card-border);"></div>

      <div class="card-title" style="font-size: 1rem; margin-bottom: 1rem;">Question-by-Question Review</div>
      <div id="scAttemptsList" style="display: flex; flex-direction: column; gap: 1rem;"></div>
    </div>
  </div>

  <!-- Add/Edit Question Modal -->
  <div id="questionModal" class="modal-overlay hidden">
    <div class="modal-content">
      <button class="modal-close" onclick="closeModal('questionModal')">&times;</button>
      <div class="card-title" id="qModalTitle" style="margin-bottom: 1.25rem;">Add MCQ</div>
      <form onsubmit="handleSaveQuestion(event)">
        <input type="hidden" id="editQId">
        <div class="form-group">
          <label>Subject</label>
          <input type="text" id="editQSubject" class="form-control" required placeholder="e.g. Java Programming">
        </div>
        <div class="form-group">
          <label>Question Text</label>
          <textarea id="editQText" class="form-control" rows="3" required></textarea>
        </div>
        <div class="form-group">
          <label>Option 1</label>
          <input type="text" id="editQOpt1" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Option 2</label>
          <input type="text" id="editQOpt2" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Option 3</label>
          <input type="text" id="editQOpt3" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Option 4</label>
          <input type="text" id="editQOpt4" class="form-control" required>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
          <div class="form-group">
            <label>Correct Option</label>
            <select id="editQCorrect" class="form-control">
              <option value="1">Option 1</option>
              <option value="2">Option 2</option>
              <option value="3">Option 3</option>
              <option value="4">Option 4</option>
            </select>
          </div>
          <div class="form-group">
            <label>Marks</label>
            <input type="number" id="editQMarks" class="form-control" value="1" min="1" max="10">
          </div>
        </div>
        <div class="form-group">
          <label>Explanation (Optional)</label>
          <input type="text" id="editQExplanation" class="form-control" placeholder="Explanation for correct answer">
        </div>
        <div style="display: flex; justify-content: flex-end; gap: 0.75rem; margin-top: 1rem;">
          <button type="button" class="btn btn-secondary" onclick="closeModal('questionModal')">Cancel</button>
          <button type="submit" class="btn btn-primary">Save MCQ</button>
        </div>
      </form>
    </div>
  </div>

  <!-- Add Student Modal -->
  <div id="addStudentModal" class="modal-overlay hidden">
    <div class="modal-content">
      <button class="modal-close" onclick="closeModal('addStudentModal')">&times;</button>
      <div class="card-title" style="margin-bottom: 1.25rem;">Register New Candidate</div>
      <form onsubmit="handleAdminAddStudent(event)">
        <div class="form-group">
          <label>Username</label>
          <input type="text" id="admRegUser" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Password</label>
          <input type="password" id="admRegPass" class="form-control" required minlength="4">
        </div>
        <div class="form-group">
          <label>Full Name</label>
          <input type="text" id="admRegName" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Email</label>
          <input type="email" id="admRegEmail" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Student ID / Roll No</label>
          <input type="text" id="admRegId" class="form-control" required>
        </div>
        <div class="form-group">
          <label>Major / Stream</label>
          <input type="text" id="admRegMajor" class="form-control" required>
        </div>
        <div style="display: flex; justify-content: flex-end; gap: 0.75rem;">
          <button type="button" class="btn btn-secondary" onclick="closeModal('addStudentModal')">Cancel</button>
          <button type="submit" class="btn btn-success">Register Candidate</button>
        </div>
      </form>
    </div>
  </div>

  <script>
    // Global State
    let currentUser = null;
    let activeExam = null;
    let examTimerInterval = null;
    let selectedSubjectForExam = null;
    let currentQuestionIdx = 0;
    let candidateAnswers = {};
    let isSubmittingExam = false;
    let questionsCache = {};
    let resultsCache = {};

    function escapeHtml(val) {
      if (val === null || val === undefined) return '';
      return String(val)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
    }

    function fillLogin(u, p) {
      document.getElementById('loginUsername').value = u;
      document.getElementById('loginPassword').value = p;
    }

    function switchAuthTab(tab) {
      document.getElementById('tabLogin').classList.toggle('active', tab === 'login');
      document.getElementById('tabRegister').classList.toggle('active', tab === 'register');
      document.getElementById('loginForm').classList.toggle('hidden', tab !== 'login');
      document.getElementById('registerForm').classList.toggle('hidden', tab !== 'register');
    }

    function closeModal(id) {
      document.getElementById(id).classList.add('hidden');
    }

    // --- Authentication ---
    async function handleLogin(e) {
      e.preventDefault();
      const u = document.getElementById('loginUsername').value.trim();
      const p = document.getElementById('loginPassword').value;

      try {
        const res = await fetch('/api/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ username: u, password: p })
        });
        const data = await res.json();
        if (!data.success) {
          alert('Login failed: ' + (data.error || 'Invalid credentials'));
          return;
        }
        currentUser = data.user;
        setupUserSession();
      } catch (err) {
        alert('Network or server error: ' + err.message);
      }
    }

    async function handleRegister(e) {
      e.preventDefault();
      const payload = {
        username: document.getElementById('regUsername').value.trim(),
        password: document.getElementById('regPassword').value,
        fullName: document.getElementById('regFullName').value.trim(),
        email: document.getElementById('regEmail').value.trim(),
        studentId: document.getElementById('regStudentId').value.trim(),
        major: document.getElementById('regMajor').value.trim()
      };

      try {
        const res = await fetch('/api/auth/register', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!data.success) {
          alert('Registration error: ' + (data.error || 'Could not register'));
          return;
        }
        alert('Registration successful! You may now log in.');
        switchAuthTab('login');
        fillLogin(payload.username, payload.password);
      } catch (err) {
        alert('Error: ' + err.message);
      }
    }

    function logout() {
      if (examTimerInterval) clearInterval(examTimerInterval);
      currentUser = null;
      activeExam = null;
      document.getElementById('authView').classList.remove('hidden');
      document.getElementById('studentView').classList.add('hidden');
      document.getElementById('adminView').classList.add('hidden');
      document.getElementById('examRoomView').classList.add('hidden');
      document.getElementById('userInfo').classList.add('hidden');
      document.getElementById('logoutBtn').classList.add('hidden');
    }

    function setupUserSession() {
      document.getElementById('authView').classList.add('hidden');
      document.getElementById('userInfo').classList.remove('hidden');
      document.getElementById('logoutBtn').classList.remove('hidden');

      document.getElementById('userNameDisplay').textContent = currentUser.fullName;
      const roleBadge = document.getElementById('userRoleBadge');
      roleBadge.textContent = currentUser.role;
      roleBadge.className = 'role-tag ' + (currentUser.role === 'ADMIN' ? 'role-admin' : 'role-student');

      if (currentUser.role === 'ADMIN') {
        document.getElementById('adminView').classList.remove('hidden');
        document.getElementById('studentView').classList.add('hidden');
        loadAdminDashboard();
      } else {
        document.getElementById('studentView').classList.remove('hidden');
        document.getElementById('adminView').classList.add('hidden');
        loadStudentDashboard();
      }
    }

    // --- Student Flow ---
    function switchStudentTab(tab) {
      document.getElementById('tabStudentExams').classList.toggle('active', tab === 'exams');
      document.getElementById('tabStudentHistory').classList.toggle('active', tab === 'history');
      document.getElementById('tabStudentProfile').classList.toggle('active', tab === 'profile');

      document.getElementById('studentExamsSec').classList.toggle('hidden', tab !== 'exams');
      document.getElementById('studentHistorySec').classList.toggle('hidden', tab !== 'history');
      document.getElementById('studentProfileSec').classList.toggle('hidden', tab !== 'profile');

      if (tab === 'history') loadStudentHistory();
      if (tab === 'profile') loadStudentProfile();
    }

    async function loadStudentDashboard() {
      try {
        const res = await fetch('/api/questions/subjects');
        const subjects = await res.json();
        const grid = document.getElementById('subjectGrid');
        grid.innerHTML = '';

        if (!subjects || subjects.length === 0) {
          grid.innerHTML = '<div style="color: var(--text-muted);">No exam subjects currently available.</div>';
          return;
        }

        subjects.forEach(s => {
          const card = document.createElement('div');
          card.className = 'subject-card';
          card.innerHTML = `
            <div>
              <div class="subject-title">${escapeHtml(s.name)}</div>
              <div class="subject-meta">${s.count} Multiple-Choice Questions Available</div>
            </div>
          `;
          const btn = document.createElement('button');
          btn.className = 'btn btn-primary';
          btn.textContent = 'Take Examination';
          btn.onclick = () => openStartExamModal(s.name);
          card.appendChild(btn);
          grid.appendChild(card);
        });
      } catch (err) {
        console.error(err);
      }
    }

    function openStartExamModal(subj) {
      selectedSubjectForExam = subj;
      document.getElementById('modalSubjectTitle').textContent = 'Configure Exam: ' + subj;
      document.getElementById('startExamModal').classList.remove('hidden');
    }

    function toggleCustomDuration(val) {
      document.getElementById('customDurationGroup').classList.toggle('hidden', val !== 'custom');
    }

    async function launchExam() {
      closeModal('startExamModal');
      let dur = document.getElementById('examDurationSelect').value;
      if (dur === 'custom') {
        dur = parseInt(document.getElementById('customDurationInput').value) || 30;
      } else {
        dur = parseInt(dur);
      }

      try {
        const res = await fetch('/api/exam/start', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            username: currentUser.username,
            subject: selectedSubjectForExam,
            durationSeconds: dur
          })
        });
        const data = await res.json();
        if (!data.success) {
          alert('Could not start exam: ' + data.error);
          return;
        }

        activeExam = data.exam;
        candidateAnswers = {};
        currentQuestionIdx = 0;
        isSubmittingExam = false;

        document.getElementById('studentView').classList.add('hidden');
        document.getElementById('examRoomView').classList.remove('hidden');
        document.getElementById('examSubjectTitle').textContent = activeExam.subject;

        startTimer(activeExam.durationSeconds);
        renderActiveQuestion();
      } catch (err) {
        alert('Error: ' + err.message);
      }
    }

    function startTimer(seconds) {
      let remaining = seconds;
      const clock = document.getElementById('examTimerDisplay');

      function updateClock() {
        const m = Math.floor(remaining / 60);
        const s = remaining % 60;
        clock.textContent = String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');

        clock.className = 'timer-clock ' + (remaining <= 10 ? 'timer-danger' : remaining <= 30 ? 'timer-warn' : 'timer-normal');

        if (remaining <= 0) {
          clearInterval(examTimerInterval);
          autoSubmitExam();
        }
        remaining--;
      }

      updateClock();
      if (examTimerInterval) clearInterval(examTimerInterval);
      examTimerInterval = setInterval(updateClock, 1000);
    }

    function renderActiveQuestion() {
      const q = activeExam.questions[currentQuestionIdx];
      document.getElementById('qCounter').textContent = `Question ${currentQuestionIdx + 1} of ${activeExam.questions.length}`;
      document.getElementById('qMarksBadge').textContent = `${q.marks} Mark(s)`;
      document.getElementById('qText').textContent = q.questionText;

      const optsList = document.getElementById('qOptionsList');
      optsList.innerHTML = '';

      q.options.forEach((opt, idx) => {
        const optNum = idx + 1;
        const item = document.createElement('div');
        const isSelected = candidateAnswers[q.id] === optNum;
        item.className = 'opt-item' + (isSelected ? ' selected' : '');
        item.onclick = () => selectOption(q.id, optNum);
        item.innerHTML = `
          <input type="radio" class="opt-radio" name="optRadio" ${isSelected ? 'checked' : ''}>
          <span>[${optNum}] ${escapeHtml(opt)}</span>
        `;
        optsList.appendChild(item);
      });

      document.getElementById('prevQBtn').disabled = (currentQuestionIdx === 0);
      document.getElementById('nextQBtn').textContent = (currentQuestionIdx === activeExam.questions.length - 1) ? 'Review Final' : 'Next Question';
    }

    function selectOption(qId, optNum) {
      candidateAnswers[qId] = optNum;
      renderActiveQuestion();
    }

    function clearChoice() {
      const q = activeExam.questions[currentQuestionIdx];
      delete candidateAnswers[q.id];
      renderActiveQuestion();
    }

    function prevQuestion() {
      if (currentQuestionIdx > 0) {
        currentQuestionIdx--;
        renderActiveQuestion();
      }
    }

    function nextQuestion() {
      if (currentQuestionIdx < activeExam.questions.length - 1) {
        currentQuestionIdx++;
        renderActiveQuestion();
      }
    }

    function confirmSubmitExam() {
      if (confirm('Are you ready to submit your exam answers?')) {
        submitExam(false);
      }
    }

    function autoSubmitExam() {
      alert('[!] TIME IS UP! Automatically submitting your examination...');
      submitExam(true);
    }

    async function submitExam(isAutoSubmit) {
      if (isSubmittingExam || !activeExam) return;
      isSubmittingExam = true;
      if (examTimerInterval) clearInterval(examTimerInterval);

      try {
        const res = await fetch('/api/exam/submit', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            sessionToken: activeExam.sessionToken,
            answers: candidateAnswers,
            submittedDueToTimeUp: isAutoSubmit
          })
        });
        const result = await res.json();

        document.getElementById('examRoomView').classList.add('hidden');
        document.getElementById('studentView').classList.remove('hidden');

        showScorecard(result);
        loadStudentDashboard();
      } catch (err) {
        alert('Error submitting exam: ' + err.message);
      }
    }

    function showScorecard(res) {
      document.getElementById('scCandidateMeta').textContent = `${res.studentName} (${res.studentUsername}) • ${res.subject} • ${res.completedAt}`;
      const badge = document.getElementById('scPassBadge');
      badge.textContent = res.passed ? 'PASSED' : 'FAILED';
      badge.className = 'badge ' + (res.passed ? 'badge-pass' : 'badge-fail');

      document.getElementById('scScoreVal').textContent = `${res.obtainedMarks} / ${res.totalMarks}`;
      document.getElementById('scPercentVal').textContent = `${res.percentage.toFixed(1)}%`;
      document.getElementById('scTimeVal').textContent = `${res.timeTakenSeconds}s`;

      const reasonBox = document.getElementById('scSubmissionReason');
      reasonBox.textContent = res.submittedDueToTimeUp 
        ? '⚠️ Auto-Submitted: Exam time ran out before manual submission. Unanswered questions were marked skipped.' 
        : '✔️ Normal Submission: Candidate completed and submitted the test normally.';
      reasonBox.style.color = res.submittedDueToTimeUp ? '#facc15' : '#4ade80';

      const list = document.getElementById('scAttemptsList');
      list.innerHTML = '';

      res.attempts.forEach((att, idx) => {
        const q = att.question;
        const card = document.createElement('div');
        card.style.background = '#0f172a';
        card.style.border = '1px solid var(--card-border)';
        card.style.borderRadius = '8px';
        card.style.padding = '1rem';

        const statusTag = att.isSkipped 
          ? '<span style="color: #94a3b8; font-weight: 700;">[SKIPPED / TIMED OUT] (0 Marks)</span>'
          : att.isCorrect 
            ? `<span style="color: #4ade80; font-weight: 700;">[CORRECT] (+${att.earnedMarks} Mark${att.earnedMarks === 1 ? '' : 's'})</span>`
            : '<span style="color: #f87171; font-weight: 700;">[INCORRECT] (0 Marks)</span>';

        card.innerHTML = `
          <div style="font-weight: 600; margin-bottom: 0.5rem;">[${idx + 1}] ${escapeHtml(q.questionText)}</div>
          <div style="font-size: 0.85rem; margin-bottom: 0.25rem;">Candidate Answer: <span style="font-weight: 600;">${escapeHtml(att.selectedOptionText)}</span></div>
          <div style="font-size: 0.85rem; margin-bottom: 0.5rem;">Correct Answer: <span style="font-weight: 600; color: #4ade80;">${escapeHtml(att.correctOptionText)}</span></div>
          <div style="font-size: 0.85rem; margin-bottom: 0.5rem;">Status: ${statusTag}</div>
          ${q.explanation ? `<div style="font-size: 0.8rem; color: var(--text-muted); border-top: 1px solid #1e293b; padding-top: 0.4rem;">💡 Explanation: ${escapeHtml(q.explanation)}</div>` : ''}
        `;
        list.appendChild(card);
      });

      document.getElementById('scorecardModal').classList.remove('hidden');
    }

    async function loadStudentHistory() {
      try {
        const res = await fetch('/api/student/history?username=' + encodeURIComponent(currentUser.username));
        const history = await res.json();
        const tbody = document.getElementById('studentHistoryTbody');
        tbody.innerHTML = '';

        if (!history || history.length === 0) {
          tbody.innerHTML = '<tr><td colspan="7" style="text-align:center; color:var(--text-muted);">No past examinations taken yet.</td></tr>';
          return;
        }

        history.forEach(h => {
          resultsCache[h.resultId] = h;
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td><code>${escapeHtml(h.resultId)}</code></td>
            <td><strong>${escapeHtml(h.subject)}</strong></td>
            <td>${h.obtainedMarks} / ${h.totalMarks}</td>
            <td>${h.percentage.toFixed(1)}%</td>
            <td><span class="badge ${h.passed ? 'badge-pass' : 'badge-fail'}">${h.passed ? 'PASS' : 'FAIL'}</span></td>
            <td>${escapeHtml(h.completedAt)}</td>
            <td><button class="btn btn-secondary btn-sm" data-result-id="${escapeHtml(h.resultId)}">Scorecard</button></td>
          `;
          tr.querySelector('button').onclick = () => showScorecard(resultsCache[h.resultId]);
          tbody.appendChild(tr);
        });
      } catch (err) {
        console.error(err);
      }
    }

    function loadStudentProfile() {
      document.getElementById('profFullName').value = currentUser.fullName || '';
      document.getElementById('profEmail').value = currentUser.email || '';
      document.getElementById('profMajor').value = currentUser.major || '';
    }

    async function handleUpdateProfile(e) {
      e.preventDefault();
      const payload = {
        username: currentUser.username,
        fullName: document.getElementById('profFullName').value.trim(),
        email: document.getElementById('profEmail').value.trim(),
        major: document.getElementById('profMajor').value.trim()
      };
      try {
        const res = await fetch('/api/student/profile', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
          currentUser.fullName = payload.fullName;
          currentUser.email = payload.email;
          currentUser.major = payload.major;
          document.getElementById('userNameDisplay').textContent = currentUser.fullName;
          alert('Profile successfully updated!');
        } else {
          alert('Error: ' + data.error);
        }
      } catch (err) {
        alert(err.message);
      }
    }

    async function handleChangePassword(e) {
      e.preventDefault();
      const payload = {
        username: currentUser.username,
        oldPassword: document.getElementById('pwdOld').value,
        newPassword: document.getElementById('pwdNew').value
      };
      try {
        const res = await fetch('/api/auth/change-password', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
          alert('Password successfully updated!');
          document.getElementById('pwdOld').value = '';
          document.getElementById('pwdNew').value = '';
        } else {
          alert('Error: ' + data.error);
        }
      } catch (err) {
        alert(err.message);
      }
    }

    // --- Admin Flow ---
    function switchAdminTab(tab) {
      document.getElementById('tabAdminQuestions').classList.toggle('active', tab === 'questions');
      document.getElementById('tabAdminStudents').classList.toggle('active', tab === 'students');
      document.getElementById('tabAdminResults').classList.toggle('active', tab === 'results');

      document.getElementById('adminQuestionsSec').classList.toggle('hidden', tab !== 'questions');
      document.getElementById('adminStudentsSec').classList.toggle('hidden', tab !== 'students');
      document.getElementById('adminResultsSec').classList.toggle('hidden', tab !== 'results');

      if (tab === 'questions') loadAdminQuestions();
      if (tab === 'students') loadAdminStudents();
      if (tab === 'results') loadAdminResults();
    }

    async function loadAdminDashboard() {
      loadAdminQuestions();
      loadAdminStudents();
      loadAdminResults();
    }

    async function loadAdminQuestions() {
      try {
        const res = await fetch('/api/admin/questions');
        const questions = await res.json();
        document.getElementById('statTotalQ').textContent = questions.length;

        const tbody = document.getElementById('adminQuestionsTbody');
        tbody.innerHTML = '';
        questionsCache = {};
        questions.forEach(q => {
          questionsCache[q.id] = q;
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td>${q.id}</td>
            <td><span class="badge" style="background:#334155;">${escapeHtml(q.subject)}</span></td>
            <td><strong>${escapeHtml(q.questionText)}</strong></td>
            <td style="color:#4ade80;">[${q.correctOption}] ${escapeHtml(q.correctOptionText)}</td>
            <td>${q.marks}</td>
            <td>
              <button class="btn btn-secondary btn-sm edit-q-btn">Edit</button>
              <button class="btn btn-danger btn-sm del-q-btn">Delete</button>
            </td>
          `;
          tr.querySelector('.edit-q-btn').onclick = () => openEditQuestionModal(questionsCache[q.id]);
          tr.querySelector('.del-q-btn').onclick = () => deleteQuestion(q.id);
          tbody.appendChild(tr);
        });
      } catch (err) {
        console.error(err);
      }
    }

    async function loadAdminStudents() {
      try {
        const res = await fetch('/api/admin/students');
        const students = await res.json();
        document.getElementById('statTotalStudents').textContent = students.length;

        const tbody = document.getElementById('adminStudentsTbody');
        tbody.innerHTML = '';
        students.forEach(s => {
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td><code>${escapeHtml(s.studentId)}</code></td>
            <td>${escapeHtml(s.username)}</td>
            <td><strong>${escapeHtml(s.fullName)}</strong></td>
            <td>${escapeHtml(s.email)}</td>
            <td>${escapeHtml(s.major)}</td>
          `;
          tbody.appendChild(tr);
        });
      } catch (err) {
        console.error(err);
      }
    }

    async function loadAdminResults() {
      try {
        const res = await fetch('/api/admin/results');
        const results = await res.json();
        document.getElementById('statTotalExams').textContent = results.length;

        if (results.length > 0) {
          const passCount = results.filter(r => r.passed).length;
          const rate = ((passCount / results.length) * 100).toFixed(0);
          document.getElementById('statPassRate').textContent = rate + '%';
        } else {
          document.getElementById('statPassRate').textContent = '0%';
        }

        const tbody = document.getElementById('adminResultsTbody');
        tbody.innerHTML = '';
        results.forEach(r => {
          resultsCache[r.resultId] = r;
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td><code>${escapeHtml(r.resultId)}</code></td>
            <td><strong>${escapeHtml(r.studentName)}</strong> (${escapeHtml(r.studentUsername)})</td>
            <td>${escapeHtml(r.subject)}</td>
            <td>${r.obtainedMarks} / ${r.totalMarks}</td>
            <td>${r.percentage.toFixed(1)}%</td>
            <td><span class="badge ${r.passed ? 'badge-pass' : 'badge-fail'}">${r.passed ? 'PASS' : 'FAIL'}</span></td>
            <td>${escapeHtml(r.completedAt)}</td>
            <td><button class="btn btn-secondary btn-sm">Inspect</button></td>
          `;
          tr.querySelector('button').onclick = () => showScorecard(resultsCache[r.resultId]);
          tbody.appendChild(tr);
        });
      } catch (err) {
        console.error(err);
      }
    }

    function openAddQuestionModal() {
      document.getElementById('qModalTitle').textContent = 'Add New Multiple-Choice Question';
      document.getElementById('editQId').value = '';
      document.getElementById('editQSubject').value = '';
      document.getElementById('editQText').value = '';
      document.getElementById('editQOpt1').value = '';
      document.getElementById('editQOpt2').value = '';
      document.getElementById('editQOpt3').value = '';
      document.getElementById('editQOpt4').value = '';
      document.getElementById('editQCorrect').value = '1';
      document.getElementById('editQMarks').value = '1';
      document.getElementById('editQExplanation').value = '';
      document.getElementById('questionModal').classList.remove('hidden');
    }

    function openEditQuestionModal(q) {
      document.getElementById('qModalTitle').textContent = 'Update Multiple-Choice Question (ID: ' + q.id + ')';
      document.getElementById('editQId').value = q.id;
      document.getElementById('editQSubject').value = q.subject;
      document.getElementById('editQText').value = q.questionText;
      document.getElementById('editQOpt1').value = q.options[0] || '';
      document.getElementById('editQOpt2').value = q.options[1] || '';
      document.getElementById('editQOpt3').value = q.options[2] || '';
      document.getElementById('editQOpt4').value = q.options[3] || '';
      document.getElementById('editQCorrect').value = String(q.correctOption);
      document.getElementById('editQMarks').value = String(q.marks);
      document.getElementById('editQExplanation').value = q.explanation || '';
      document.getElementById('questionModal').classList.remove('hidden');
    }

    async function handleSaveQuestion(e) {
      e.preventDefault();
      const idVal = document.getElementById('editQId').value;
      const payload = {
        id: idVal ? parseInt(idVal) : 0,
        subject: document.getElementById('editQSubject').value.trim(),
        questionText: document.getElementById('editQText').value.trim(),
        options: [
          document.getElementById('editQOpt1').value.trim(),
          document.getElementById('editQOpt2').value.trim(),
          document.getElementById('editQOpt3').value.trim(),
          document.getElementById('editQOpt4').value.trim()
        ],
        correctOption: parseInt(document.getElementById('editQCorrect').value),
        marks: parseInt(document.getElementById('editQMarks').value) || 1,
        explanation: document.getElementById('editQExplanation').value.trim()
      };

      const isUpdate = !!idVal;
      try {
        const res = await fetch('/api/admin/questions', {
          method: isUpdate ? 'PUT' : 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
          closeModal('questionModal');
          loadAdminQuestions();
        } else {
          alert('Error: ' + data.error);
        }
      } catch (err) {
        alert(err.message);
      }
    }

    async function deleteQuestion(id) {
      if (!confirm('Are you sure you want to delete Question ID ' + id + '?')) return;
      try {
        const res = await fetch('/api/admin/questions?id=' + id, { method: 'DELETE' });
        const data = await res.json();
        if (data.success) {
          loadAdminQuestions();
        } else {
          alert('Error deleting: ' + data.error);
        }
      } catch (err) {
        alert(err.message);
      }
    }

    function openAddStudentModal() {
      document.getElementById('admRegUser').value = '';
      document.getElementById('admRegPass').value = '';
      document.getElementById('admRegName').value = '';
      document.getElementById('admRegEmail').value = '';
      document.getElementById('admRegId').value = '';
      document.getElementById('admRegMajor').value = '';
      document.getElementById('addStudentModal').classList.remove('hidden');
    }

    async function handleAdminAddStudent(e) {
      e.preventDefault();
      const payload = {
        username: document.getElementById('admRegUser').value.trim(),
        password: document.getElementById('admRegPass').value,
        fullName: document.getElementById('admRegName').value.trim(),
        email: document.getElementById('admRegEmail').value.trim(),
        studentId: document.getElementById('admRegId').value.trim(),
        major: document.getElementById('admRegMajor').value.trim()
      };
      try {
        const res = await fetch('/api/admin/students', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
          closeModal('addStudentModal');
          loadAdminStudents();
        } else {
          alert('Error: ' + data.error);
        }
      } catch (err) {
        alert(err.message);
      }
    }
  </script>
</body>
</html>
""";
}
