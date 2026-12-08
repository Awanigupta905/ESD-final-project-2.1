import { useState } from 'react';

export function CourseList({ courses, isAdmin, availableCourses = [], onAddCourse, onRemoveCourse, busy }) {
  const [courseId, setCourseId] = useState('');
  return (
    <section className="course-section">
      <div className="panel-header course-header"><div><span className="eyebrow">CURRICULUM</span><h3>Registered courses</h3></div><span className="count-badge">{courses.length}</span></div>
      {isAdmin && <div className="course-manager">
        <label htmlFor="course-to-add">Add an existing course</label>
        <div className="course-manager-controls">
          <select id="course-to-add" value={courseId} onChange={(event) => setCourseId(event.target.value)} disabled={busy || availableCourses.length === 0}>
            <option value="">{availableCourses.length ? 'Choose a course' : 'No unlinked courses available'}</option>
            {availableCourses.map((course) => <option key={course.id} value={course.id}>{course.code} - {course.name}</option>)}
          </select>
          <button className="primary-button" disabled={!courseId || busy} onClick={async () => { await onAddCourse(courseId); setCourseId(''); }}>{busy ? 'Saving…' : 'Add course'}</button>
        </div>
      </div>}
      {courses.length === 0 ? <div className="courses-empty">There are no courses registered under this specialisation yet.</div> : (
        <div className="course-table-wrap">
          <table className="course-table">
            <thead><tr><th>COURSE</th><th>FACULTY</th><th>YEAR / TERM</th><th>CREDITS</th><th>CAPACITY</th>{isAdmin && <th>MANAGE</th>}</tr></thead>
            <tbody>{courses.map((course) => (
              <tr key={course.id}>
                <td><b>{course.code}</b><span>{course.name}</span><small>{course.description}</small></td>
                <td>{course.faculty}</td>
                <td>{course.year}<small>{course.term}</small></td>
                <td>{course.credits}</td>
                <td>{course.capacity}</td>
                {isAdmin && <td><button className="text-button remove-course" disabled={busy} onClick={() => onRemoveCourse(course.id)}>Remove</button></td>}
              </tr>
            ))}</tbody>
          </table>
        </div>
      )}
    </section>
  );
}
