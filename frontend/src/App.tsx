import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import './App.css'

type Role = 'public' | 'user' | 'manager' | 'admin'

type Course = {
  id: number
  code: string
  title: string
  description: string
  category: string
  instructor: string
  credits: number
  capacity: number
  available: boolean
  averageRating: number | null
  reviewCount: number
  approvedEnrollments: number
  seatsLeft: number
}

type Enrollment = {
  id: number
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED'
  studentName: string
  studentEmail: string
  courseCode: string
  courseTitle: string
  note: string | null
  managerComment: string | null
}

type CourseDraft = Omit<
  Course,
  'id' | 'approvedEnrollments' | 'seatsLeft' | 'reviewCount'
> & {
  reviewCount: number
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api'

const credentials: Record<Exclude<Role, 'public'>, string> = {
  admin: 'Basic ' + btoa('admin:admin123'),
  manager: 'Basic ' + btoa('manager:manager123'),
  user: 'Basic ' + btoa('user:user123'),
}

const fallbackCourses: Course[] = [
  {
    id: 1,
    code: 'CS101',
    title: 'Introduction to Programming',
    description: 'Core Java and problem solving foundations.',
    category: 'Computer Science',
    instructor: 'Dr. Aigerim S.',
    credits: 4,
    capacity: 30,
    available: true,
    averageRating: 4.7,
    reviewCount: 82,
    approvedEnrollments: 12,
    seatsLeft: 18,
  },
  {
    id: 2,
    code: 'CS220',
    title: 'Database Systems',
    description: 'Relational modelling, SQL, indexing, and transactions.',
    category: 'Computer Science',
    instructor: 'Prof. Daniyar K.',
    credits: 3,
    capacity: 24,
    available: true,
    averageRating: 4.5,
    reviewCount: 64,
    approvedEnrollments: 17,
    seatsLeft: 7,
  },
  {
    id: 3,
    code: 'BUS140',
    title: 'Business Analytics',
    description: 'Decision dashboards, metrics, and data storytelling.',
    category: 'Business',
    instructor: 'Ms. Laura Chen',
    credits: 3,
    capacity: 28,
    available: true,
    averageRating: 4.3,
    reviewCount: 51,
    approvedEnrollments: 11,
    seatsLeft: 17,
  },
]

const emptyCourse: CourseDraft = {
  code: '',
  title: '',
  description: '',
  category: 'Computer Science',
  instructor: '',
  credits: 3,
  capacity: 25,
  available: true,
  averageRating: 4.5,
  reviewCount: 0,
}

const initialStudent = {
  studentNumber: 'S1007',
  fullName: 'Student User',
  email: 'student.user@example.com',
  major: 'Computer Science',
  yearLevel: 2,
}

function App() {
  const [role, setRole] = useState<Role>('public')
  const [courses, setCourses] = useState<Course[]>(fallbackCourses)
  const [enrollments, setEnrollments] = useState<Enrollment[]>([])
  const [selectedCourseId, setSelectedCourseId] = useState<number>(1)
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('all')
  const [availableOnly, setAvailableOnly] = useState(true)
  const [student, setStudent] = useState(initialStudent)
  const [courseDraft, setCourseDraft] = useState<CourseDraft>(emptyCourse)
  const [message, setMessage] = useState('Public course catalog is ready.')
  const [loading, setLoading] = useState(false)

  const categories = useMemo(
    () => Array.from(new Set(courses.map((course) => course.category))).sort(),
    [courses],
  )

  useEffect(() => {
    void loadCourses()
  }, [])

  useEffect(() => {
    if (role === 'manager' || role === 'admin') {
      void loadEnrollments()
    }
  }, [role])

  async function api<T>(path: string, options: RequestInit = {}, authRole?: Exclude<Role, 'public'>) {
    const headers = new Headers(options.headers)
    headers.set('Content-Type', 'application/json')
    if (authRole) {
      headers.set('Authorization', credentials[authRole])
    }

    const response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    })

    if (!response.ok) {
      const error = await response.json().catch(() => null)
      throw new Error(error?.message ?? `Request failed with ${response.status}`)
    }

    if (response.status === 204) {
      return undefined as T
    }
    return (await response.json()) as T
  }

  async function loadCourses() {
    setLoading(true)
    try {
      const params = new URLSearchParams()
      if (search.trim()) params.set('search', search.trim())
      if (category !== 'all') params.set('category', category)
      if (availableOnly) params.set('available', 'true')
      const data = await api<Course[]>(`/courses?${params}`)
      setCourses(data)
      setMessage('Course catalog loaded from the backend.')
    } catch {
      setCourses(fallbackCourses)
      setMessage('Backend is offline, showing local demo data.')
    } finally {
      setLoading(false)
    }
  }

  async function loadEnrollments() {
    try {
      const data = await api<Enrollment[]>('/enrollments', {}, role === 'admin' ? 'admin' : 'manager')
      setEnrollments(data)
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not load enrollments.')
    }
  }

  async function registerCourse(event: FormEvent) {
    event.preventDefault()
    try {
      const payload = {
        student,
        courseId: selectedCourseId,
        note: 'Requested from the React course registration portal.',
      }
      await api<Enrollment>('/enrollments', {
        method: 'POST',
        body: JSON.stringify(payload),
      }, 'user')
      setMessage('Enrollment request submitted for manager approval.')
      await loadCourses()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Registration failed.')
    }
  }

  async function addCourse(event: FormEvent) {
    event.preventDefault()
    try {
      await api<Course>('/courses', {
        method: 'POST',
        body: JSON.stringify(courseDraft),
      }, 'admin')
      setCourseDraft(emptyCourse)
      setMessage('Course created successfully.')
      await loadCourses()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Course creation failed.')
    }
  }

  async function toggleCourse(course: Course) {
    try {
      await api<Course>(`/courses/${course.id}`, {
        method: 'PUT',
        body: JSON.stringify({ ...course, available: !course.available }),
      }, 'admin')
      setMessage(`${course.code} availability updated.`)
      await loadCourses()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Course update failed.')
    }
  }

  async function reviewEnrollment(id: number, decision: 'approve' | 'reject') {
    try {
      await api<Enrollment>(`/enrollments/${id}/${decision}`, {
        method: 'PATCH',
        body: JSON.stringify({
          managerComment: decision === 'approve' ? 'Approved for this semester.' : 'Rejected by manager.',
        }),
      }, 'manager')
      setMessage(`Enrollment ${decision}d.`)
      await loadEnrollments()
      await loadCourses()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Enrollment review failed.')
    }
  }

  const pendingEnrollments = enrollments.filter((item) => item.status === 'PENDING')

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Student Course Registration</p>
          <h1>Course catalog and enrollment workflow</h1>
        </div>
        <label className="role-picker">
          <span>Role</span>
          <select value={role} onChange={(event) => setRole(event.target.value as Role)}>
            <option value="public">Anyone</option>
            <option value="user">User</option>
            <option value="manager">Manager</option>
            <option value="admin">Admin</option>
          </select>
        </label>
      </header>

      <section className="toolbar" aria-label="Course filters">
        <label>
          <span>Search</span>
          <input
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Course, teacher, code"
          />
        </label>
        <label>
          <span>Category</span>
          <select value={category} onChange={(event) => setCategory(event.target.value)}>
            <option value="all">All categories</option>
            {categories.map((item) => (
              <option value={item} key={item}>{item}</option>
            ))}
          </select>
        </label>
        <label className="checkline">
          <input
            type="checkbox"
            checked={availableOnly}
            onChange={(event) => setAvailableOnly(event.target.checked)}
          />
          <span>Available only</span>
        </label>
        <button type="button" onClick={loadCourses} disabled={loading}>
          {loading ? 'Loading' : 'Apply'}
        </button>
      </section>

      <p className="status-line">{message}</p>

      <section className="workspace">
        <div className="catalog" aria-label="Course catalog">
          {courses.map((course) => (
            <article className="course-card" key={course.id}>
              <div className="course-head">
                <span className="code">{course.code}</span>
                <span className={course.available ? 'pill open' : 'pill closed'}>
                  {course.available ? 'Open' : 'Closed'}
                </span>
              </div>
              <h2>{course.title}</h2>
              <p>{course.description}</p>
              <dl>
                <div>
                  <dt>Instructor</dt>
                  <dd>{course.instructor}</dd>
                </div>
                <div>
                  <dt>Credits</dt>
                  <dd>{course.credits}</dd>
                </div>
                <div>
                  <dt>Seats</dt>
                  <dd>{course.seatsLeft}/{course.capacity}</dd>
                </div>
                <div>
                  <dt>Rating</dt>
                  <dd>{course.averageRating ?? 'New'} ({course.reviewCount})</dd>
                </div>
              </dl>
              <div className="course-actions">
                {role === 'user' && course.available && (
                  <button type="button" onClick={() => setSelectedCourseId(course.id)}>
                    Select
                  </button>
                )}
                {role === 'admin' && (
                  <button type="button" onClick={() => toggleCourse(course)}>
                    {course.available ? 'Close' : 'Open'}
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>

        <aside className="side-panel">
          {role === 'public' && (
            <section>
              <h2>Anyone access</h2>
              <p>Search, filter, and review course details without login.</p>
              <div className="metric-row">
                <span>{courses.length}</span>
                <small>visible courses</small>
              </div>
            </section>
          )}

          {role === 'user' && (
            <form onSubmit={registerCourse}>
              <h2>Register course</h2>
              <label>
                <span>Selected course</span>
                <select
                  value={selectedCourseId}
                  onChange={(event) => setSelectedCourseId(Number(event.target.value))}
                >
                  {courses.filter((course) => course.available).map((course) => (
                    <option value={course.id} key={course.id}>
                      {course.code} - {course.title}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                <span>Full name</span>
                <input
                  value={student.fullName}
                  onChange={(event) => setStudent({ ...student, fullName: event.target.value })}
                />
              </label>
              <label>
                <span>Email</span>
                <input
                  value={student.email}
                  onChange={(event) => setStudent({ ...student, email: event.target.value })}
                />
              </label>
              <button type="submit">Submit request</button>
            </form>
          )}

          {role === 'manager' && (
            <section>
              <h2>Approve enrollments</h2>
              <div className="queue">
                {pendingEnrollments.length === 0 && <p>No pending requests.</p>}
                {pendingEnrollments.map((enrollment) => (
                  <article className="queue-item" key={enrollment.id}>
                    <strong>{enrollment.studentName}</strong>
                    <span>{enrollment.courseCode} - {enrollment.courseTitle}</span>
                    <div className="split-actions">
                      <button type="button" onClick={() => reviewEnrollment(enrollment.id, 'approve')}>
                        Approve
                      </button>
                      <button type="button" className="secondary" onClick={() => reviewEnrollment(enrollment.id, 'reject')}>
                        Reject
                      </button>
                    </div>
                  </article>
                ))}
              </div>
            </section>
          )}

          {role === 'admin' && (
            <form onSubmit={addCourse}>
              <h2>Manage courses</h2>
              <label>
                <span>Code</span>
                <input
                  value={courseDraft.code}
                  onChange={(event) => setCourseDraft({ ...courseDraft, code: event.target.value })}
                  placeholder="CS330"
                />
              </label>
              <label>
                <span>Title</span>
                <input
                  value={courseDraft.title}
                  onChange={(event) => setCourseDraft({ ...courseDraft, title: event.target.value })}
                  placeholder="Web Engineering"
                />
              </label>
              <label>
                <span>Description</span>
                <textarea
                  value={courseDraft.description}
                  onChange={(event) => setCourseDraft({ ...courseDraft, description: event.target.value })}
                  placeholder="Short course description"
                />
              </label>
              <div className="form-grid">
                <label>
                  <span>Category</span>
                  <input
                    value={courseDraft.category}
                    onChange={(event) => setCourseDraft({ ...courseDraft, category: event.target.value })}
                  />
                </label>
                <label>
                  <span>Instructor</span>
                  <input
                    value={courseDraft.instructor}
                    onChange={(event) => setCourseDraft({ ...courseDraft, instructor: event.target.value })}
                  />
                </label>
                <label>
                  <span>Credits</span>
                  <input
                    type="number"
                    value={courseDraft.credits}
                    onChange={(event) => setCourseDraft({ ...courseDraft, credits: Number(event.target.value) })}
                  />
                </label>
                <label>
                  <span>Capacity</span>
                  <input
                    type="number"
                    value={courseDraft.capacity}
                    onChange={(event) => setCourseDraft({ ...courseDraft, capacity: Number(event.target.value) })}
                  />
                </label>
              </div>
              <button type="submit">Add course</button>
            </form>
          )}
        </aside>
      </section>
    </main>
  )
}

export default App
