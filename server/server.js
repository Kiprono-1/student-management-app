const express = require('express');
const cors = require('cors');
const path = require('path');
const sqlite3 = require('sqlite3').verbose();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// Serve static HTML web portal
app.use(express.static(path.join(__dirname, 'public')));

// Initialize SQLite database on remote server
const db = new sqlite3.Database('./remote_students.db', (err) => {
    if (err) {
        console.error('Failed to open database:', err.message);
    } else {
        console.log('Connected to SQLite database on remote server.');
    }
});

// Create students table
db.run(`
    CREATE TABLE IF NOT EXISTS students (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        reg_number TEXT NOT NULL UNIQUE,
        email TEXT NOT NULL,
        phone TEXT NOT NULL,
        gender TEXT NOT NULL,
        course TEXT NOT NULL,
        year TEXT NOT NULL
    )
`);

// GET all students
app.get('/api/students', (req, res) => {
    const query = 'SELECT id, name, reg_number AS regNumber, email, phone, gender, course, year FROM students ORDER BY id DESC';
    db.all(query, [], (err, rows) => {
        if (err) {
            return res.status(500).json({ success: false, message: err.message });
        }
        res.json(rows);
    });
});

// GET search students
app.get('/api/students/search', (req, res) => {
    const keyword = req.query.keyword || '';
    const query = `
        SELECT id, name, reg_number AS regNumber, email, phone, gender, course, year
        FROM students
        WHERE name LIKE ? OR reg_number LIKE ?
        ORDER BY id DESC
    `;
    const searchPattern = `%${keyword}%`;
    db.all(query, [searchPattern, searchPattern], (err, rows) => {
        if (err) {
            return res.status(500).json({ success: false, message: err.message });
        }
        res.json(rows);
    });
});

// POST add new student
app.post('/api/students', (req, res) => {
    const { name, regNumber, email, phone, gender, course, year } = req.body;

    if (!name || !regNumber || !email || !phone || !gender || !course || !year) {
        return res.status(400).json({ success: false, message: 'All fields are required.' });
    }

    const query = `
        INSERT INTO students (name, reg_number, email, phone, gender, course, year)
        VALUES (?, ?, ?, ?, ?, ?, ?)
    `;

    db.run(query, [name, regNumber, email, phone, gender, course, year], function (err) {
        if (err) {
            if (err.message.includes('UNIQUE constraint failed')) {
                return res.status(409).json({ success: false, message: 'Registration number already exists!' });
            }
            return res.status(500).json({ success: false, message: err.message });
        }

        res.status(201).json({
            success: true,
            message: 'Student added successfully!',
            student: { id: this.lastID, name, regNumber, email, phone, gender, course, year }
        });
    });
});

// PUT update student
app.put('/api/students/:id', (req, res) => {
    const studentId = req.params.id;
    const { name, regNumber, email, phone, gender, course, year } = req.body;

    const query = `
        UPDATE students
        SET name = ?, reg_number = ?, email = ?, phone = ?, gender = ?, course = ?, year = ?
        WHERE id = ?
    `;

    db.run(query, [name, regNumber, email, phone, gender, course, year, studentId], function (err) {
        if (err) {
            if (err.message.includes('UNIQUE constraint failed')) {
                return res.status(409).json({ success: false, message: 'Registration number already exists!' });
            }
            return res.status(500).json({ success: false, message: err.message });
        }

        if (this.changes === 0) {
            return res.status(404).json({ success: false, message: 'Student record not found.' });
        }

        res.json({
            success: true,
            message: 'Student updated successfully!',
            student: { id: parseInt(studentId), name, regNumber, email, phone, gender, course, year }
        });
    });
});

// DELETE student
app.delete('/api/students/:id', (req, res) => {
    const studentId = req.params.id;

    db.run('DELETE FROM students WHERE id = ?', [studentId], function (err) {
        if (err) {
            return res.status(500).json({ success: false, message: err.message });
        }

        if (this.changes === 0) {
            return res.status(404).json({ success: false, message: 'Student record not found.' });
        }

        res.json({ success: true, message: 'Student deleted successfully!' });
    });
});

// Fallback to index.html
app.get('*', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Start Express Server
app.listen(PORT, '0.0.0.0', () => {
    console.log(`Server listening on http://0.0.0.0:${PORT}`);
});
