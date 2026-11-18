import React, { useState, useEffect, useContext } from 'react';
import { useParams } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import api from '../services/api';
import { AuthContext } from '../context/AuthContext';

const STARTER_CODES = {
  java: `import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Write your solution here
        System.out.println("0 1");
    }
}`,
  python: `import sys

def main():
    # Write your solution here
    print("0 1")

if __name__ == "__main__":
    main()`,
  cpp: `#include <iostream>
using namespace std;

int main() {
    // Write your solution here
    cout << "0 1" << endl;
    return 0;
}`,
  javascript: `const fs = require('fs');
const input = fs.readFileSync(0, 'utf-8');

// Write your solution here
console.log("0 1");`
};

const LANGUAGE_IDS = {
  java: { id: 62, name: 'Java' },
  python: { id: 71, name: 'Python' },
  cpp: { id: 54, name: 'C++' },
  javascript: { id: 63, name: 'JavaScript' }
};

const EditorPage = () => {
  const { id } = useParams();
  const { user } = useContext(AuthContext);

  const [problem, setProblem] = useState(null);
  const [language, setLanguage] = useState('java');
  const [sourceCode, setSourceCode] = useState(STARTER_CODES.java);
  const [customInput, setCustomInput] = useState('');
  const [output, setOutput] = useState(null);
  const [running, setRunning] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submissionResult, setSubmissionResult] = useState(null);

  useEffect(() => {
    fetchProblemDetails();
  }, [id]);

  const fetchProblemDetails = async () => {
    try {
      const res = await api.get(`/api/v1/problems/${id}`);
      setProblem(res.data);
      if (res.data.sampleTestCases && res.data.sampleTestCases.length > 0) {
        setCustomInput(res.data.sampleTestCases[0].inputData);
      }
    } catch (err) {
      console.error('Failed to load problem:', err);
    }
  };

  const handleLanguageChange = (e) => {
    const newLang = e.target.value;
    setLanguage(newLang);
    setSourceCode(STARTER_CODES[newLang] || '');
  };

  const handleRunCode = async () => {
    setRunning(true);
    setOutput(null);
    setSubmissionResult(null);
    try {
      const res = await api.post('/api/v1/execute', {
        sourceCode,
        languageId: LANGUAGE_IDS[language].id,
        stdin: customInput
      });
      setOutput(res.data);
    } catch (err) {
      setOutput({ stderr: err.response?.data?.message || 'Execution error.' });
    } finally {
      setRunning(false);
    }
  };

  const handleSubmitSolution = async () => {
    if (!user) {
      alert('Please log in first to submit your solution.');
      return;
    }
    setSubmitting(true);
    setSubmissionResult(null);
    try {
      const res = await api.post('/api/v1/submissions', {
        problemId: problem.id,
        userId: user.id,
        languageId: LANGUAGE_IDS[language].id,
        languageName: LANGUAGE_IDS[language].name,
        sourceCode
      });
      setSubmissionResult(res.data);
    } catch (err) {
      alert(err.response?.data?.message || 'Submission evaluation failed.');
    } finally {
      setSubmitting(false);
    }
  };

  if (!problem) return <div className="loading-spinner">Loading problem workspace...</div>;

  return (
    <div className="editor-workspace">
      {/* Left Pane: Problem Description */}
      <div className="problem-pane">
        <div className="problem-meta">
          <h2>{problem.title}</h2>
          <span className={`badge-difficulty ${problem.difficulty.toLowerCase()}`}>{problem.difficulty}</span>
        </div>
        <div className="problem-body">
          <p className="problem-desc">{problem.description}</p>
          
          {problem.constraints && (
            <div className="section-block">
              <h4>Constraints</h4>
              <code>{problem.constraints}</code>
            </div>
          )}

          {problem.inputFormat && (
            <div className="section-block">
              <h4>Input Format</h4>
              <p>{problem.inputFormat}</p>
            </div>
          )}

          {problem.outputFormat && (
            <div className="section-block">
              <h4>Output Format</h4>
              <p>{problem.outputFormat}</p>
            </div>
          )}

          <div className="section-block">
            <h4>Sample Test Cases</h4>
            {problem.sampleTestCases?.map((tc, idx) => (
              <div key={idx} className="sample-case">
                <strong>Input:</strong>
                <pre>{tc.inputData}</pre>
                <strong>Expected Output:</strong>
                <pre>{tc.expectedOutput}</pre>
                {tc.explanation && <p className="tc-expl"><em>{tc.explanation}</em></p>}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Right Pane: Monaco Editor & Console */}
      <div className="code-pane">
        <div className="editor-toolbar">
          <select value={language} onChange={handleLanguageChange} className="select-lang">
            <option value="java">Java (OpenJDK 21)</option>
            <option value="python">Python 3.10</option>
            <option value="cpp">C++ (GCC 9.2)</option>
            <option value="javascript">JavaScript (Node.js)</option>
          </select>

          <div className="toolbar-actions">
            <button onClick={handleRunCode} disabled={running} className="btn-run">
              {running ? 'Running...' : '▶ Run Code'}
            </button>
            <button onClick={handleSubmitSolution} disabled={submitting} className="btn-submit">
              {submitting ? 'Evaluating...' : '✓ Submit Solution'}
            </button>
          </div>
        </div>

        <div className="monaco-wrapper">
          <Editor
            height="100%"
            language={language}
            value={sourceCode}
            onChange={(val) => setSourceCode(val || '')}
            theme="vs-dark"
            options={{
              fontSize: 14,
              minimap: { enabled: false },
              automaticLayout: true,
              scrollBeyondLastLine: false,
              fontFamily: "'Fira Code', monospace"
            }}
          />
        </div>

        {/* Console Drawer */}
        <div className="console-drawer">
          <div className="console-tabs">
            <span>Terminal Output & Results</span>
          </div>
          <div className="console-content">
            {output && (
              <div className="output-panel">
                <div className={`status-pill ${output.statusId === 3 ? 'accepted' : 'rejected'}`}>
                  Status: {output.statusDescription || 'Completed'}
                </div>
                {output.stdout && (
                  <div>
                    <strong>STDOUT:</strong>
                    <pre className="stdout-text">{output.stdout}</pre>
                  </div>
                )}
                {output.compileOutput && (
                  <div>
                    <strong>Compiler Output:</strong>
                    <pre className="stderr-text">{output.compileOutput}</pre>
                  </div>
                )}
                {output.stderr && (
                  <div>
                    <strong>STDERR:</strong>
                    <pre className="stderr-text">{output.stderr}</pre>
                  </div>
                )}
              </div>
            )}

            {submissionResult && (
              <div className="submission-summary">
                <div className={`summary-header ${submissionResult.status === 'ACCEPTED' ? 'success' : 'fail'}`}>
                  <h3>Result: {submissionResult.status}</h3>
                  <p>Score: {submissionResult.score}% | Passed: {submissionResult.passedTestCases}/{submissionResult.totalTestCases} Test Cases</p>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default EditorPage;
