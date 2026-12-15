export interface MarpQuestion {
  question: string;
  expected: string;
  pdf: string;
  pages: number[];
}

export const QUESTIONS: MarpQuestion[] = [
  // Introduction to MARP
  {
    question: 'When is MARP updated and re-published each year?',
    expected: 'On or about the 1st September.',
    pdf: 'Intro-to-MARP.pdf',
    pages: [6],
  },
  {
    question: 'What version of MARP applies to a student after graduation?',
    expected: 'The Annual Version of MARP applicable at the point of graduation.',
    pdf: 'Intro-to-MARP.pdf',
    pages: [8, 10],
  },
  {
    question: 'Who does MARP apply to?',
    expected:
      'All students currently registered with the University, or with a collaborative teaching partner (CTP) where the programme of study leads to an award of the University.',
    pdf: 'Intro-to-MARP.pdf',
    pages: [5],
  },

  // Academic appeals
  {
    question: 'How long do I have to appeal after my results are published?',
    expected:
      '15 calendar days from the formal publication of results. MBChB students must declare their intention to appeal within 10 calendar days.',
    pdf: 'Academic-Appeals.pdf',
    pages: [3],
  },
  {
    question: 'How long does the University aim to take to complete the academic appeals process?',
    expected: 'Within 90 calendar days.',
    pdf: 'Academic-Appeals.pdf',
    pages: [5],
  },

  // Assessment
  {
    question:
      'What is the penalty for submitting postgraduate coursework up to three days late without an extension?',
    expected: '10 percentage points are deducted. After three days the mark is zero.',
    pdf: 'General-Regs.pdf',
    pages: [9],
  },
  {
    question: 'What aggregation score do I need for a first class honours degree?',
    expected: '17.5 to 24.0.',
    pdf: 'UG-Assess-Regs.pdf',
    pages: [12],
  },
  {
    // Last year's regulations are also in MARP and say the same, but only the current ones count.
    question: 'What is the pass mark for a taught Masters degree?',
    expected: '50%.',
    pdf: 'PGT-Assess-Regs.pdf',
    pages: [4],
  },
  {
    question: 'What overall average do I need for a distinction in a taught Masters degree?',
    expected: '70% or more.',
    pdf: 'PGT-Assess-Regs.pdf',
    pages: [5],
  },
  {
    question:
      'What is the penalty for medical students who submit coursework up to three days late?',
    expected:
      'A deduction of one grade and one ranking point. If that would take the mark below a pass, it is recorded as a pass.',
    pdf: 'Medical-Assess-Regs.pdf',
    pages: [5],
  },

  // Studying
  {
    question: 'What is the longest single period a taught student can intercalate for?',
    expected: '24 consecutive months.',
    pdf: 'Study-Regs.pdf',
    pages: [12],
  },
  {
    question: 'What is the maximum period of registration for taught students?',
    expected:
      'The normal length of the programme plus two years. Periods of intercalation are not counted.',
    pdf: 'Study-Regs.pdf',
    pages: [7],
  },
  {
    question: 'How recent must my previous learning be to count for recognition of prior learning?',
    expected:
      'It must be from the five years immediately before the start of the course, unless the applicant can show that their learning has continued in a professional or similar context.',
    pdf: 'RPL.pdf',
    pages: [5],
  },
  {
    question:
      'Is it plagiarism to submit my own work that I have already submitted for another assessment?',
    expected:
      'Yes, submitting the same or almost identical own work again is plagiarism, unless the programme allows earlier work to be developed into the dissertation or thesis.',
    pdf: 'Academic-Integrity-Regs.pdf',
    pages: [5],
  },

  // Postgraduate research
  {
    question: 'What is the word limit for abstracts in postgraduate research theses?',
    expected: 'The abstract should not exceed 300 words.',
    pdf: 'PGR-Regs.pdf',
    pages: [33],
  },
];
