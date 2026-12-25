import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { projectsAPI, modulesAPI, bugsAPI } from '../api/api';

function BugForm() {
  const { projectId: routeProjectId, id: bugId } = useParams();
  const navigate = useNavigate();
  const isEditMode = Boolean(bugId);

  const [loading, setLoading] = useState(true);
  const [loadingModules, setLoadingModules] = useState(false);
  const [saving, setSaving] = useState(false);
  const [checkingDuplicates, setCheckingDuplicates] = useState(false);
  const [error, setError] = useState('');
  const [assignmentResult, setAssignmentResult] = useState(null);
  const [duplicateMatches, setDuplicateMatches] = useState(null);

  const [allProjects, setAllProjects] = useState([]);
  const [selectedProjectId, setSelectedProjectId] = useState(routeProjectId || '');
  const [project, setProject] = useState(null);
  const [modules, setModules] = useState([]);

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    moduleId: '',
    severity: 'MEDIUM',
    priority: 'MEDIUM',
    environment: '',
    stepsToReproduce: '',
    expectedResult: '',
    actualResult: '',
  });

  // Initial load
  useEffect(() => {
    initForm();
  }, [routeProjectId, bugId]);

  const initForm = async () => {
    setLoading(true);
    setError('');
    try {
      if (isEditMode) {
        // Fetch existing bug
        const bugRes = await bugsAPI.getById(bugId);
        const bug = bugRes.data.data;
        setFormData({
          title: bug.title,
          description: bug.description || '',
          moduleId: bug.moduleId,
          severity: bug.severity,
          priority: bug.priority,
          environment: bug.environment || '',
          stepsToReproduce: bug.stepsToReproduce || '',
          expectedResult: bug.expectedResult || '',
          actualResult: bug.actualResult || '',
        });

        setSelectedProjectId(bug.projectId);
        const [projRes, modRes] = await Promise.all([
          projectsAPI.getById(bug.projectId),
          modulesAPI.getByProject(bug.projectId),
        ]);
        setProject(projRes.data.data);
        setModules(modRes.data.data || []);
      } else {
        // Create mode: fetch all projects available
        const projListRes = await projectsAPI.getAll();
        const availableProjects = projListRes.data?.data || [];
        setAllProjects(availableProjects);

        const initialProjectId = routeProjectId || (availableProjects.length > 0 ? String(availableProjects[0].id) : '');
        setSelectedProjectId(initialProjectId);

        if (initialProjectId) {
          const [projRes, modRes] = await Promise.all([
            projectsAPI.getById(initialProjectId),
            modulesAPI.getByProject(initialProjectId),
          ]);
          setProject(projRes.data.data);
          const projectModules = modRes.data.data || [];
          setModules(projectModules);
        }
      }
    } catch (err) {
      console.error('Error loading bug form data:', err);
      setError('Failed to load form data. Please check if the project exists.');
    } finally {
      setLoading(false);
    }
  };

  // When QA changes project in create mode, fetch the modules for that project dynamically
  const handleProjectChange = async (e) => {
    const newProjectId = e.target.value;
    setSelectedProjectId(newProjectId);
    setFormData((prev) => ({ ...prev, moduleId: '' }));
    setLoadingModules(true);
    setError('');
    try {
      const [projRes, modRes] = await Promise.all([
        projectsAPI.getById(newProjectId),
        modulesAPI.getByProject(newProjectId),
      ]);
      setProject(projRes.data.data);
      const projectModules = modRes.data.data || [];
      setModules(projectModules);
    } catch (err) {
      console.error('Error loading project modules:', err);
      setError('Failed to load modules for the selected project.');
    } finally {
      setLoadingModules(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.title.trim()) {
      setError('Bug title is required');
      return;
    }
    if (!isEditMode && !formData.moduleId) {
      setError('Please select a module where this bug occurs.');
      return;
    }

    // For create mode, check for duplicates first
    if (!isEditMode) {
      await checkForDuplicates();
    } else {
      // Edit mode - directly update
      await updateBug();
    }
  };

  const checkForDuplicates = async () => {
    setCheckingDuplicates(true);
    setError('');
    
    try {
      const duplicateCheckData = {
        title: formData.title,
        description: formData.description,
        stepsToReproduce: formData.stepsToReproduce,
        expectedResult: formData.expectedResult,
        actualResult: formData.actualResult,
        environment: formData.environment,
      };

      const res = await bugsAPI.checkDuplicates(duplicateCheckData);
      const result = res.data?.data;

      if (result && result.hasDuplicates && result.matches && result.matches.length > 0) {
        // Show duplicate warning modal
        setDuplicateMatches(result);
        setCheckingDuplicates(false);
      } else {
        // No duplicates found, proceed with creation
        await createBug();
      }
    } catch (err) {
      console.error('Error checking duplicates:', err);
      // Display error and do NOT proceed with bug creation
      setError(
        'Failed to check for duplicate bugs. ' +
        'Please check your connection and try again, or contact support if the problem persists.'
      );
      setCheckingDuplicates(false);
    }
  };

  const createBug = async () => {
    setSaving(true);
    setError('');
    setDuplicateMatches(null);

    try {
      const res = await bugsAPI.create(selectedProjectId, formData.moduleId, formData);
      const createdBug = res.data?.data;
      setAssignmentResult(createdBug);
    } catch (err) {
      console.error('Error creating bug:', err);
      setError(err.response?.data?.message || 'Failed to create bug.');
    } finally {
      setSaving(false);
      setCheckingDuplicates(false);
    }
  };

  const updateBug = async () => {
    setSaving(true);
    setError('');

    try {
      await bugsAPI.update(bugId, formData);
      navigate(`/bugs/${bugId}`);
    } catch (err) {
      console.error('Error updating bug:', err);
      setError(err.response?.data?.message || 'Failed to update bug.');
      setSaving(false);
    }
  };

  const handleCancelDuplicateCheck = () => {
    setDuplicateMatches(null);
    setCheckingDuplicates(false);
  };

  const handleForceSubmit = () => {
    createBug();
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-gray-500 font-medium">Loading form...</div>
      </div>
    );
  }

  const currentProjectId = isEditMode ? project?.id : selectedProjectId;

  return (
    <div className="min-h-screen bg-gray-50 pb-12">
      {/* Header */}
      <header className="bg-white shadow-sm border-b">
        <div className="max-w-4xl mx-auto px-4 py-4 flex justify-between items-center">
          <div className="flex items-center gap-3">
            <Link
              to={isEditMode ? `/bugs/${bugId}` : currentProjectId ? `/projects/${currentProjectId}/bugs` : '/'}
              className="text-blue-600 hover:text-blue-800 text-sm font-medium"
            >
              ← Back
            </Link>
            <span className="text-gray-300">/</span>
            <h1 className="text-xl font-bold text-gray-900">
              {isEditMode ? `Edit Bug #${bugId}` : `Report New Bug (${project?.name || 'Select Project'})`}
            </h1>
          </div>
          {project?.projectManagerName && (
            <span className="text-xs bg-gray-100 text-gray-600 px-2.5 py-1 rounded-full font-medium">
              PM: {project.projectManagerName}
            </span>
          )}
        </div>
      </header>

      {/* Main Content Form */}
      <main className="max-w-4xl mx-auto px-4 py-6">
        <div className="bg-white rounded-xl border border-gray-200 shadow-sm p-6 sm:p-8">
          {error && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6 text-sm">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-6">
            {/* Project Selection in Create Mode */}
            {!isEditMode && allProjects.length > 0 && (
              <div>
                <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                  Project <span className="text-red-500">*</span>
                </label>
                <select
                  value={selectedProjectId}
                  onChange={handleProjectChange}
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-blue-500 font-medium"
                  required
                >
                  {allProjects.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name} {p.projectManagerName ? `(Manager: ${p.projectManagerName})` : ''}
                    </option>
                  ))}
                </select>
                <p className="text-xs text-gray-500 mt-1">
                  Selecting a project loads all modules created by the project manager for this project.
                </p>
              </div>
            )}

            {/* Title */}
            <div>
              <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                Bug Title <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                placeholder="e.g., Application crashes on submit button click in checkout"
                className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                required
              />
            </div>

            {/* Module, Severity, Priority in 3-col grid */}
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              {/* Module */}
              <div>
                <div className="flex items-center justify-between mb-1.5">
                  <label className="block text-sm font-semibold text-gray-800">
                    Module {!isEditMode && <span className="text-red-500">*</span>}
                  </label>
                  {!isEditMode && (
                    <span className="text-xs text-gray-500 font-normal">
                      {loadingModules ? 'Loading...' : `(${modules.length} available)`}
                    </span>
                  )}
                </div>
                <select
                  name="moduleId"
                  value={formData.moduleId}
                  onChange={handleChange}
                  disabled={isEditMode || loadingModules || modules.length === 0}
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100 disabled:text-gray-500"
                  required
                >
                  <option value="">
                    {loadingModules
                      ? 'Loading modules...'
                      : modules.length === 0
                      ? '-- No modules in this project --'
                      : '-- Select Module (where bug occurred) --'}
                  </option>
                  {modules.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name}{m.description ? ` — ${m.description}` : ''}
                    </option>
                  ))}
                </select>
                {modules.length === 0 && !loadingModules && (
                  <p className="text-xs text-amber-600 mt-1">
                    ⚠️ No modules available. Ask the Project Manager to add modules to this project first.
                  </p>
                )}
                {isEditMode && (
                  <p className="text-xs text-gray-400 mt-1">Module cannot be changed after creation.</p>
                )}
              </div>

              {/* Severity */}
              <div>
                <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                  Severity <span className="text-red-500">*</span>
                </label>
                <select
                  name="severity"
                  value={formData.severity}
                  onChange={handleChange}
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-blue-500"
                >
                  <option value="CRITICAL">Critical (System Down / Blocker)</option>
                  <option value="HIGH">High (Major Feature Broken)</option>
                  <option value="MEDIUM">Medium (Normal Issue)</option>
                  <option value="LOW">Low (Minor / Cosmetic)</option>
                </select>
              </div>

              {/* Priority */}
              <div>
                <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                  Priority <span className="text-red-500">*</span>
                </label>
                <select
                  name="priority"
                  value={formData.priority}
                  onChange={handleChange}
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm bg-white focus:ring-2 focus:ring-blue-500"
                >
                  <option value="CRITICAL">Critical (Fix Immediately)</option>
                  <option value="HIGH">High (Fix in Current Sprint)</option>
                  <option value="MEDIUM">Medium (Fix in Next Release)</option>
                  <option value="LOW">Low (Fix When Convenient)</option>
                </select>
              </div>
            </div>

            {/* Environment */}
            <div>
              <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                Environment / System Details
              </label>
              <input
                type="text"
                name="environment"
                value={formData.environment}
                onChange={handleChange}
                placeholder="e.g., macOS Sonoma, Chrome 128, Staging Server v1.4"
                className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500"
              />
            </div>

            {/* Description */}
            <div>
              <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                Description / Overview
              </label>
              <textarea
                name="description"
                value={formData.description}
                onChange={handleChange}
                rows={3}
                placeholder="Provide a general summary of the issue..."
                className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500"
              />
            </div>

            {/* Steps to Reproduce */}
            <div>
              <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                Steps to Reproduce
              </label>
              <textarea
                name="stepsToReproduce"
                value={formData.stepsToReproduce}
                onChange={handleChange}
                rows={4}
                placeholder="1. Navigate to /cart&#10;2. Click on 'Proceed to Checkout'&#10;3. Leave ZIP code empty and click Pay"
                className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm font-mono text-xs leading-relaxed focus:ring-2 focus:ring-blue-500"
              />
            </div>

            {/* Expected vs Actual Result (2 columns) */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                  Expected Result
                </label>
                <textarea
                  name="expectedResult"
                  value={formData.expectedResult}
                  onChange={handleChange}
                  rows={3}
                  placeholder="Form validation error should appear under ZIP field."
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div>
                <label className="block text-sm font-semibold text-gray-800 mb-1.5">
                  Actual Result
                </label>
                <textarea
                  name="actualResult"
                  value={formData.actualResult}
                  onChange={handleChange}
                  rows={3}
                  placeholder="White screen of death (500 Internal Server Error in console)."
                  className="w-full px-3.5 py-2.5 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500"
                />
              </div>
            </div>

            {/* Action buttons */}
            <div className="flex justify-end items-center gap-3 pt-4 border-t">
              <button
                type="button"
                onClick={() =>
                  navigate(isEditMode ? `/bugs/${bugId}` : currentProjectId ? `/projects/${currentProjectId}/bugs` : '/')
                }
                className="px-5 py-2.5 border border-gray-300 text-gray-700 rounded-lg text-sm font-semibold hover:bg-gray-100 transition-colors"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={saving || checkingDuplicates || (!isEditMode && modules.length === 0)}
                className="px-6 py-2.5 bg-red-600 text-white rounded-lg text-sm font-semibold hover:bg-red-700 transition-colors shadow-sm disabled:opacity-50"
              >
                {checkingDuplicates ? 'Checking for duplicates...' : saving ? 'Saving...' : isEditMode ? 'Update Bug' : 'Submit Bug Report'}
              </button>
            </div>
          </form>
        </div>
      </main>

      {/* Duplicate Detection Warning Modal */}
      {duplicateMatches && duplicateMatches.hasDuplicates && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-4xl w-full shadow-2xl border border-gray-100 overflow-hidden transform transition-all">
            {/* Modal Header */}
            <div className="p-6 bg-gradient-to-r from-amber-600 to-orange-600 text-white">
              <div className="flex items-center gap-3">
                <span className="text-3xl">⚠️</span>
                <div>
                  <h2 className="text-xl font-bold">Potential Duplicate Bugs Detected</h2>
                  <p className="text-xs text-white/90 mt-0.5">
                    Found {duplicateMatches.matches.length} similar bug{duplicateMatches.matches.length > 1 ? 's' : ''} already reported (Threshold: {Math.round(duplicateMatches.threshold * 100)}%)
                  </p>
                </div>
              </div>
            </div>

            {/* Modal Body */}
            <div className="p-6 space-y-4 max-h-[70vh] overflow-y-auto">
              <div className="bg-amber-50 border border-amber-200 rounded-lg p-4">
                <p className="text-sm text-amber-900 font-medium">
                  🔍 We found existing bugs that appear similar to yours. Please review them before submitting:
                </p>
              </div>

              {/* Your Bug Summary */}
              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                <h3 className="text-xs font-bold text-blue-900 uppercase tracking-wider mb-2">
                  Your Bug Report
                </h3>
                <div className="space-y-2">
                  <div>
                    <span className="text-xs font-semibold text-blue-800">Title:</span>
                    <p className="text-sm text-gray-900 mt-1">{formData.title}</p>
                  </div>
                  {formData.description && (
                    <div>
                      <span className="text-xs font-semibold text-blue-800">Description:</span>
                      <p className="text-sm text-gray-700 mt-1">{formData.description}</p>
                    </div>
                  )}
                </div>
              </div>

              {/* Matching Bugs */}
              <div>
                <h3 className="text-xs font-bold text-gray-700 uppercase tracking-wider mb-3">
                  Similar Existing Bugs (Sorted by Similarity)
                </h3>
                <div className="space-y-3">
                  {duplicateMatches.matches.map((match, index) => (
                    <div
                      key={match.bugId}
                      className="bg-white border border-gray-200 rounded-lg p-4 hover:border-amber-400 transition-colors"
                    >
                      <div className="flex items-start justify-between gap-3 mb-3">
                        <div className="flex-1">
                          <div className="flex items-center gap-2 mb-1">
                            <span className="text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full font-bold">
                              #{index + 1} Match - {Math.round(match.similarityScore * 100)}% Similar
                            </span>
                            <span className="text-xs bg-gray-100 text-gray-700 px-2 py-0.5 rounded font-medium">
                              Bug #{match.bugId}
                            </span>
                            <span className={`text-xs px-2 py-0.5 rounded font-medium ${
                              match.status === 'OPEN' ? 'bg-blue-100 text-blue-800' :
                              match.status === 'ASSIGNED' ? 'bg-purple-100 text-purple-800' :
                              match.status === 'IN_PROGRESS' ? 'bg-yellow-100 text-yellow-800' :
                              match.status === 'RESOLVED' ? 'bg-green-100 text-green-800' :
                              'bg-gray-100 text-gray-800'
                            }`}>
                              {match.status}
                            </span>
                          </div>
                          <h4 className="text-sm font-bold text-gray-900 mb-2">{match.title}</h4>
                          {match.description && (
                            <p className="text-xs text-gray-600 line-clamp-2 mb-2">{match.description}</p>
                          )}
                          <div className="flex flex-wrap gap-2 text-xs text-gray-500">
                            {match.projectName && (
                              <span>📁 {match.projectName} / {match.moduleName}</span>
                            )}
                            {match.assignedDeveloperName && (
                              <span>👤 {match.assignedDeveloperName}</span>
                            )}
                            <span>🏷️ {match.severity} / {match.priority}</span>
                            {match.createdAt && (
                              <span>📅 {new Date(match.createdAt).toLocaleDateString()}</span>
                            )}
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={() => window.open(`/bugs/${match.bugId}`, '_blank')}
                          className="px-3 py-1.5 text-xs font-semibold text-blue-700 hover:text-blue-900 hover:bg-blue-50 rounded border border-blue-200 transition-colors whitespace-nowrap"
                        >
                          View →
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="bg-gray-50 border border-gray-200 rounded-lg p-4 text-xs text-gray-600">
                <p className="font-medium">💡 What to do next:</p>
                <ul className="mt-2 space-y-1 ml-4 list-disc">
                  <li>Review the similar bugs above to see if your issue is already reported</li>
                  <li>If your bug is the same, click <strong>Cancel</strong> to avoid duplication</li>
                  <li>If your bug is different despite similarity, click <strong>Submit Anyway</strong></li>
                </ul>
              </div>
            </div>

            {/* Modal Actions */}
            <div className="bg-gray-50 px-6 py-4 flex justify-end gap-3 border-t">
              <button
                type="button"
                onClick={handleCancelDuplicateCheck}
                className="px-5 py-2.5 border border-gray-300 text-gray-700 rounded-lg text-sm font-semibold hover:bg-gray-100 transition-colors"
              >
                Cancel Submission
              </button>
              <button
                type="button"
                onClick={handleForceSubmit}
                disabled={saving}
                className="px-5 py-2.5 bg-red-600 text-white rounded-lg text-sm font-semibold hover:bg-red-700 transition-colors shadow-sm disabled:opacity-50"
              >
                {saving ? 'Submitting...' : 'Submit Anyway'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Dynamic Priority Queue Assignment Result Modal */}
      {assignmentResult && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-2xl w-full shadow-2xl border border-gray-100 overflow-hidden transform transition-all animate-fadeIn">
            {/* Modal Header */}
            <div className={`p-6 ${assignmentResult.assignedDeveloperName ? 'bg-gradient-to-r from-emerald-600 to-teal-700 text-white' : 'bg-gradient-to-r from-amber-600 to-orange-600 text-white'}`}>
              <div className="flex items-center gap-3">
                <span className="text-3xl">
                  {assignmentResult.assignedDeveloperName ? '🎯' : '⚠️'}
                </span>
                <div>
                  <h2 className="text-xl font-bold">
                    {assignmentResult.assignedDeveloperName
                      ? 'Bug Created & Automatically Assigned!'
                      : 'Bug Created (Pending Assignment)'}
                  </h2>
                  <p className="text-xs text-white/90 mt-0.5">
                    Module-Based Dynamic Priority Queue Algorithm Assessment
                  </p>
                </div>
              </div>
            </div>

            {/* Modal Body */}
            <div className="p-6 space-y-5">
              {/* Assignment Banner */}
              {assignmentResult.assignedDeveloperName ? (
                <div className="bg-emerald-50 border border-emerald-200 rounded-xl p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
                  <div>
                    <div className="text-xs font-semibold uppercase tracking-wider text-emerald-700">
                      Top-Ranked Developer Assigned
                    </div>
                    <div className="text-lg font-bold text-gray-900 mt-0.5 flex items-center gap-2">
                      <span>👤 {assignmentResult.assignedDeveloperName}</span>
                      <span className="text-xs bg-emerald-100 text-emerald-800 px-2 py-0.5 rounded-full font-semibold">
                        Rank #1
                      </span>
                    </div>
                    <div className="text-xs text-gray-500 mt-1">
                      Module: <span className="font-medium text-gray-700">{assignmentResult.moduleName}</span>
                    </div>
                  </div>
                  {assignmentResult.assignmentScore != null && (
                    <div className="text-right">
                      <div className="text-xs text-gray-500">Queue Score</div>
                      <div className="text-2xl font-black text-emerald-700">
                        {assignmentResult.assignmentScore}
                        <span className="text-xs font-normal text-gray-500">/100</span>
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <div className="bg-amber-50 border border-amber-200 rounded-xl p-4">
                  <div className="text-xs font-bold text-amber-800 uppercase tracking-wide">
                    Unassigned Status
                  </div>
                  <p className="text-xs text-amber-900 mt-1">
                    {assignmentResult.assignmentMessage ||
                      'No eligible active developers are mapped to this module. Bug remains OPEN for manual Project Manager assignment.'}
                  </p>
                </div>
              )}

              {/* Priority Queue Candidates Snapshot */}
              {assignmentResult.candidateScores && assignmentResult.candidateScores.length > 0 && (
                <div>
                  <div className="flex items-center justify-between mb-2">
                    <h3 className="text-xs font-bold text-gray-700 uppercase tracking-wider">
                      Module Developer Queue Ranking Snapshot
                    </h3>
                    <span className="text-xs text-gray-400">
                      Weights: Workload 60% · Experience 40%
                    </span>
                  </div>
                  <div className="border border-gray-200 rounded-lg overflow-hidden">
                    <div className="overflow-x-auto max-h-56">
                      <table className="w-full text-left text-xs">
                        <thead className="bg-gray-50 text-gray-600 font-semibold border-b">
                          <tr>
                            <th className="py-2 px-3">Rank</th>
                            <th className="py-2 px-3">Developer</th>
                            <th className="py-2 px-3 text-center">Active Work</th>
                            <th className="py-2 px-3 text-center">Tenure</th>
                            <th className="py-2 px-3 text-right">Score</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-gray-100">
                          {assignmentResult.candidateScores.map((c) => (
                            <tr
                              key={c.developerId}
                              className={c.selected ? 'bg-emerald-50/70 font-semibold' : 'hover:bg-gray-50'}
                            >
                              <td className="py-2 px-3">
                                {c.selected ? (
                                  <span className="bg-emerald-600 text-white text-[10px] px-1.5 py-0.5 rounded font-bold">
                                    #1
                                  </span>
                                ) : (
                                  `#${c.rank}`
                                )}
                              </td>
                              <td className="py-2 px-3">
                                <div>{c.developerName}</div>
                                {c.roleOnModule && (
                                  <div className="text-[10px] text-gray-500 font-normal">
                                    {c.roleOnModule}
                                  </div>
                                )}
                              </td>
                              <td className="py-2 px-3 text-center text-gray-600 font-normal">
                                {c.activeBugsCount} bugs · {c.activeModulesCount} mods
                              </td>
                              <td className="py-2 px-3 text-center text-gray-600 font-normal">
                                {c.tenureYears} yrs
                              </td>
                              <td className="py-2 px-3 text-right font-mono font-bold text-gray-900">
                                {c.compositeScore}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              )}

              {/* Bug Summary */}
              <div className="bg-gray-50 rounded-lg p-3 text-xs text-gray-600 flex items-center justify-between">
                <div>
                  <span className="font-semibold text-gray-800">Bug #{assignmentResult.id}:</span>{' '}
                  {assignmentResult.title}
                </div>
                <div className="flex gap-2">
                  <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-purple-100 text-purple-800">
                    {assignmentResult.severity}
                  </span>
                  <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-blue-100 text-blue-800">
                    {assignmentResult.priority}
                  </span>
                </div>
              </div>
            </div>

            {/* Modal Actions */}
            <div className="bg-gray-50 px-6 py-4 flex justify-end gap-3 border-t">
              <button
                type="button"
                onClick={() => {
                  setAssignmentResult(null);
                  setFormData({
                    title: '',
                    description: '',
                    moduleId: formData.moduleId,
                    severity: 'MEDIUM',
                    priority: 'MEDIUM',
                    environment: '',
                    stepsToReproduce: '',
                    expectedResult: '',
                    actualResult: '',
                  });
                }}
                className="px-4 py-2 border border-gray-300 text-gray-700 rounded-lg text-xs font-semibold hover:bg-gray-100"
              >
                Report Another Bug
              </button>
              <button
                type="button"
                onClick={() => navigate(`/bugs/${assignmentResult.id}`)}
                className="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-xs font-semibold shadow-sm"
              >
                View Bug Details →
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default BugForm;
