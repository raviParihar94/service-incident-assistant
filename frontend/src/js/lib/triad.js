/** The three measures of the RAG triad. percent is null when it was not measured. */
export function triad(report, live) {
  return [
    {
      name: 'Context relevance',
      question: 'Are the similar incidents about the question?',
      percent: report.relevance,
      advice: 'Improve the search, or add incidents and words that people really use.',
    },
    {
      name: 'Groundedness',
      question: 'Does every step come from an approved fix?',
      percent: live.stepsChecked ? Math.round((100 * live.stepsGrounded) / live.stepsChecked) : null,
      advice: 'A step was shown that is not in the approved fix. Find out why before anything else.',
    },
    {
      name: 'Answer relevance',
      question: 'Is the answer about the question?',
      percent: report.answerRelevance ?? null,
      advice: 'Write fixes for the types that are missed, or add phrases to the existing ones.',
    },
  ];
}

/** An invented step can cause damage, so it comes before any other weakness. */
export function weakest(parts) {
  const grounded = parts.find((part) => part.name === 'Groundedness');
  if (grounded.percent !== null && grounded.percent < 100) return grounded;
  const low = parts.filter((part) => part.percent !== null && part.percent < 100);
  return low.length ? low.reduce((a, b) => (b.percent < a.percent ? b : a)) : null;
}
