import { useEffect, useMemo, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import {
  BarChart3,
  CircleDollarSign,
  Gauge,
  LayoutDashboard,
  ListChecks,
  Loader2,
  LogOut,
  PiggyBank,
  Plus,
  ReceiptText,
  Search,
  Tags,
  Target,
  Wallet,
} from 'lucide-react'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import './App.css'

type Role = 'USER' | 'ADMIN'
type TransactionType = 'INCOME' | 'EXPENSE'
type View = 'dashboard' | 'transactions' | 'categories' | 'budgets' | 'goals'

type LoginResponse = {
  id: number
  fullName: string
  email: string
  role: Role
  token: string
  message: string
}

type Category = {
  id: number
  name: string
  type: TransactionType
  userId: number
  createdAt: string
}

type Transaction = {
  id: number
  amount: number
  description: string
  type: TransactionType
  transactionDate: string
  categoryId: number
  categoryName: string
  userId: number
  createdAt: string
}

type Budget = {
  id: number
  amountLimit: number
  month: number
  year: number
  categoryId: number
  categoryName: string
  userId: number
  createdAt: string
}

type BudgetCheck = {
  budgetId: number
  categoryName: string
  budgetLimit: number
  spent: number
  remaining: number
  status: 'OK' | 'EXCEEDED'
}

type SavingGoal = {
  id: number
  name: string
  targetAmount: number
  currentAmount: number
  progressPercentage: number
  userId: number
  createdAt: string
}

type MonthlySummary = {
  month: number
  year: number
  totalIncome: number
  totalExpense: number
  balance: number
}

type CategoryExpense = {
  categoryName: string
  totalAmount: number
}

type IncomeVsExpense = {
  month: number
  income: number
  expense: number
  balance: number
}

const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
const categoryColors = ['#ef6f61', '#f5b84b', '#2f9e8f', '#3f7cac', '#8c6ff7', '#d96c9f']
const defaultMonth = 6
const defaultYear = 2026

function money(value: number) {
  return new Intl.NumberFormat('en-US', {
    maximumFractionDigits: 0,
  }).format(Number(value || 0))
}

function compactMoney(value: number) {
  return new Intl.NumberFormat('en-US', {
    notation: 'compact',
    maximumFractionDigits: 1,
  }).format(Number(value || 0))
}

function App() {
  const [session, setSession] = useState<LoginResponse | null>(() => {
    const saved = localStorage.getItem('finance-session')
    return saved ? JSON.parse(saved) : null
  })
  const [view, setView] = useState<View>('dashboard')
  const [loginEmail, setLoginEmail] = useState('demo@finance.com')
  const [loginPassword, setLoginPassword] = useState('password123')
  const [authError, setAuthError] = useState('')
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)

  const [categories, setCategories] = useState<Category[]>([])
  const [transactions, setTransactions] = useState<Transaction[]>([])
  const [budgets, setBudgets] = useState<Budget[]>([])
  const [budgetChecks, setBudgetChecks] = useState<BudgetCheck[]>([])
  const [goals, setGoals] = useState<SavingGoal[]>([])
  const [summary, setSummary] = useState<MonthlySummary | null>(null)
  const [categoryExpenses, setCategoryExpenses] = useState<CategoryExpense[]>([])
  const [incomeVsExpense, setIncomeVsExpense] = useState<IncomeVsExpense[]>([])

  const [transactionForm, setTransactionForm] = useState({
    amount: '75000',
    description: 'Coffee and groceries',
    type: 'EXPENSE' as TransactionType,
    transactionDate: '2026-06-15',
    categoryId: '',
  })
  const [goalForm, setGoalForm] = useState({
    name: 'Home office setup',
    targetAmount: '9000000',
    currentAmount: '1200000',
  })

  const token = session?.token

  const expenseCategories = useMemo(
    () => categories.filter((category) => category.type === 'EXPENSE'),
    [categories],
  )
  const incomeCategories = useMemo(
    () => categories.filter((category) => category.type === 'INCOME'),
    [categories],
  )

  useEffect(() => {
    if (!session) return
    void loadData()
  }, [session])

  useEffect(() => {
    const pool = transactionForm.type === 'INCOME' ? incomeCategories : expenseCategories
    if (pool.length && !pool.some((category) => String(category.id) === transactionForm.categoryId)) {
      setTransactionForm((current) => ({ ...current, categoryId: String(pool[0].id) }))
    }
  }, [expenseCategories, incomeCategories, transactionForm.categoryId, transactionForm.type])

  async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
    const response = await fetch(path, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers,
      },
    })

    if (!response.ok) {
      const body = await response.json().catch(() => null)
      throw new Error(body?.message || `Request failed: ${response.status}`)
    }

    if (response.status === 204) {
      return undefined as T
    }

    return response.json()
  }

  async function login(event: FormEvent) {
    event.preventDefault()
    setAuthError('')
    setLoading(true)

    try {
      const data = await api<LoginResponse>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email: loginEmail, password: loginPassword }),
      })
      localStorage.setItem('finance-session', JSON.stringify(data))
      setSession(data)
    } catch (error) {
      setAuthError(error instanceof Error ? error.message : 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  async function loadData() {
    setLoading(true)
    try {
      const [
        categoriesData,
        transactionsData,
        budgetsData,
        budgetChecksData,
        goalsData,
        summaryData,
        categoryExpensesData,
        incomeVsExpenseData,
      ] = await Promise.all([
        api<Category[]>('/api/categories'),
        api<Transaction[]>('/api/transactions'),
        api<Budget[]>('/api/budgets'),
        api<BudgetCheck[]>(`/api/budgets/check?month=${defaultMonth}&year=${defaultYear}`),
        api<SavingGoal[]>('/api/saving-goals'),
        api<MonthlySummary>(`/api/statistics/monthly-summary?month=${defaultMonth}&year=${defaultYear}`),
        api<CategoryExpense[]>(`/api/statistics/expenses-by-category?month=${defaultMonth}&year=${defaultYear}`),
        api<IncomeVsExpense[]>(`/api/statistics/income-vs-expense?year=${defaultYear}`),
      ])

      setCategories(categoriesData)
      setTransactions(transactionsData)
      setBudgets(budgetsData)
      setBudgetChecks(budgetChecksData)
      setGoals(goalsData)
      setSummary(summaryData)
      setCategoryExpenses(categoryExpensesData)
      setIncomeVsExpense(incomeVsExpenseData)
    } finally {
      setLoading(false)
    }
  }

  async function createTransaction(event: FormEvent) {
    event.preventDefault()
    setSaving(true)
    try {
      await api<Transaction>('/api/transactions', {
        method: 'POST',
        body: JSON.stringify({
          amount: Number(transactionForm.amount),
          description: transactionForm.description,
          type: transactionForm.type,
          transactionDate: transactionForm.transactionDate,
          categoryId: Number(transactionForm.categoryId),
        }),
      })
      await loadData()
    } finally {
      setSaving(false)
    }
  }

  async function createGoal(event: FormEvent) {
    event.preventDefault()
    setSaving(true)
    try {
      await api<SavingGoal>('/api/saving-goals', {
        method: 'POST',
        body: JSON.stringify({
          name: goalForm.name,
          targetAmount: Number(goalForm.targetAmount),
          currentAmount: Number(goalForm.currentAmount),
        }),
      })
      await loadData()
    } finally {
      setSaving(false)
    }
  }

  function logout() {
    localStorage.removeItem('finance-session')
    setSession(null)
  }

  if (!session) {
    return (
      <main className="auth-screen">
        <section className="auth-panel">
          <div className="brand-mark">
            <Wallet size={24} />
          </div>
          <h1>Finance Tracker</h1>
          <p>Sign in with the seeded demo account and review the API through a real dashboard.</p>
          <form className="auth-form" onSubmit={login}>
            <label>
              Email
              <input value={loginEmail} onChange={(event) => setLoginEmail(event.target.value)} />
            </label>
            <label>
              Password
              <input
                type="password"
                value={loginPassword}
                onChange={(event) => setLoginPassword(event.target.value)}
              />
            </label>
            {authError && <div className="error-line">{authError}</div>}
            <button type="submit" disabled={loading}>
              {loading ? <Loader2 className="spin" size={18} /> : <CircleDollarSign size={18} />}
              Sign in
            </button>
          </form>
        </section>
      </main>
    )
  }

  const chartData = incomeVsExpense.map((item) => ({
    month: monthNames[item.month - 1],
    income: item.income,
    expense: item.expense,
  }))

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="logo-row">
          <div className="logo-icon">
            <Wallet size={22} />
          </div>
          <div>
            <strong>Finance</strong>
            <span>Tracker API</span>
          </div>
        </div>

        <nav>
          <NavButton icon={<LayoutDashboard size={18} />} label="Dashboard" active={view === 'dashboard'} onClick={() => setView('dashboard')} />
          <NavButton icon={<ReceiptText size={18} />} label="Transactions" active={view === 'transactions'} onClick={() => setView('transactions')} />
          <NavButton icon={<Tags size={18} />} label="Categories" active={view === 'categories'} onClick={() => setView('categories')} />
          <NavButton icon={<Gauge size={18} />} label="Budgets" active={view === 'budgets'} onClick={() => setView('budgets')} />
          <NavButton icon={<Target size={18} />} label="Saving Goals" active={view === 'goals'} onClick={() => setView('goals')} />
        </nav>
      </aside>

      <main className="workspace">
        <header className="topbar">
          <div className="search-box">
            <Search size={18} />
            <span>Search transactions, categories, goals</span>
          </div>
          <div className="period-pill">June 2026</div>
          <div className="profile">
            <div className="avatar">{session.fullName.charAt(0)}</div>
            <div>
              <strong>{session.fullName}</strong>
              <span>{session.email}</span>
            </div>
            <button className="icon-button" title="Log out" onClick={logout}>
              <LogOut size={18} />
            </button>
          </div>
        </header>

        {loading && <div className="loading-bar">Refreshing dashboard data...</div>}

        {view === 'dashboard' && (
          <Dashboard
            summary={summary}
            categoryExpenses={categoryExpenses}
            chartData={chartData}
            transactions={transactions}
            budgetChecks={budgetChecks}
            goals={goals}
          />
        )}

        {view === 'transactions' && (
          <section className="content-grid">
            <Panel title="Add Transaction" icon={<Plus size={18} />}>
              <form className="stack-form" onSubmit={createTransaction}>
                <div className="segmented">
                  <button type="button" className={transactionForm.type === 'EXPENSE' ? 'selected' : ''} onClick={() => setTransactionForm((current) => ({ ...current, type: 'EXPENSE' }))}>Expense</button>
                  <button type="button" className={transactionForm.type === 'INCOME' ? 'selected' : ''} onClick={() => setTransactionForm((current) => ({ ...current, type: 'INCOME' }))}>Income</button>
                </div>
                <input value={transactionForm.amount} onChange={(event) => setTransactionForm((current) => ({ ...current, amount: event.target.value }))} placeholder="Amount" />
                <input value={transactionForm.description} onChange={(event) => setTransactionForm((current) => ({ ...current, description: event.target.value }))} placeholder="Description" />
                <input type="date" value={transactionForm.transactionDate} onChange={(event) => setTransactionForm((current) => ({ ...current, transactionDate: event.target.value }))} />
                <select value={transactionForm.categoryId} onChange={(event) => setTransactionForm((current) => ({ ...current, categoryId: event.target.value }))}>
                  {(transactionForm.type === 'INCOME' ? incomeCategories : expenseCategories).map((category) => (
                    <option key={category.id} value={category.id}>{category.name}</option>
                  ))}
                </select>
                <button type="submit" disabled={saving || !transactionForm.categoryId}>
                  {saving ? <Loader2 className="spin" size={18} /> : <Plus size={18} />}
                  Save transaction
                </button>
              </form>
            </Panel>
            <Panel title="Transactions" icon={<ReceiptText size={18} />} wide>
              <TransactionTable transactions={transactions} />
            </Panel>
          </section>
        )}

        {view === 'categories' && (
          <Panel title="Categories" icon={<Tags size={18} />}>
            <div className="tile-grid">
              {categories.map((category) => (
                <div className="category-tile" key={category.id}>
                  <span className={category.type === 'INCOME' ? 'dot income' : 'dot expense'} />
                  <strong>{category.name}</strong>
                  <small>{category.type}</small>
                </div>
              ))}
            </div>
          </Panel>
        )}

        {view === 'budgets' && (
          <Panel title="Budgets" icon={<Gauge size={18} />}>
            <div className="section-note">
              {budgets.length} configured budgets for the current workspace
            </div>
            <div className="budget-list">
              {budgetChecks.map((budget) => (
                <ProgressRow
                  key={budget.budgetId}
                  label={budget.categoryName}
                  value={budget.spent}
                  limit={budget.budgetLimit}
                  status={budget.status}
                />
              ))}
            </div>
          </Panel>
        )}

        {view === 'goals' && (
          <section className="content-grid">
            <Panel title="Add Saving Goal" icon={<Plus size={18} />}>
              <form className="stack-form" onSubmit={createGoal}>
                <input value={goalForm.name} onChange={(event) => setGoalForm((current) => ({ ...current, name: event.target.value }))} placeholder="Goal name" />
                <input value={goalForm.targetAmount} onChange={(event) => setGoalForm((current) => ({ ...current, targetAmount: event.target.value }))} placeholder="Target amount" />
                <input value={goalForm.currentAmount} onChange={(event) => setGoalForm((current) => ({ ...current, currentAmount: event.target.value }))} placeholder="Current amount" />
                <button type="submit" disabled={saving}>
                  {saving ? <Loader2 className="spin" size={18} /> : <PiggyBank size={18} />}
                  Create goal
                </button>
              </form>
            </Panel>
            <Panel title="Saving Goals" icon={<Target size={18} />} wide>
              <div className="goals-grid">
                {goals.map((goal) => (
                  <GoalCard key={goal.id} goal={goal} />
                ))}
              </div>
            </Panel>
          </section>
        )}
      </main>
    </div>
  )
}

function NavButton({ icon, label, active, onClick }: { icon: ReactNode; label: string; active: boolean; onClick: () => void }) {
  return (
    <button className={`nav-button ${active ? 'active' : ''}`} onClick={onClick}>
      {icon}
      {label}
    </button>
  )
}

function Panel({ title, icon, children, wide = false }: { title: string; icon: ReactNode; children: ReactNode; wide?: boolean }) {
  return (
    <section className={`panel ${wide ? 'wide' : ''}`}>
      <div className="panel-header">
        <div>
          {icon}
          <h2>{title}</h2>
        </div>
      </div>
      {children}
    </section>
  )
}

function Dashboard({
  summary,
  categoryExpenses,
  chartData,
  transactions,
  budgetChecks,
  goals,
}: {
  summary: MonthlySummary | null
  categoryExpenses: CategoryExpense[]
  chartData: { month: string; income: number; expense: number }[]
  transactions: Transaction[]
  budgetChecks: BudgetCheck[]
  goals: SavingGoal[]
}) {
  return (
    <div className="dashboard">
      <section className="metric-grid">
        <Metric icon={<Wallet size={20} />} label="Balance" value={summary?.balance || 0} tone="balance" />
        <Metric icon={<CircleDollarSign size={20} />} label="Income" value={summary?.totalIncome || 0} tone="income" />
        <Metric icon={<ReceiptText size={20} />} label="Expenses" value={summary?.totalExpense || 0} tone="expense" />
        <Metric icon={<PiggyBank size={20} />} label="Saving Goals" value={goals.reduce((sum, goal) => sum + goal.currentAmount, 0)} tone="saving" />
      </section>

      <section className="chart-grid">
        <Panel title="Income vs Expense" icon={<BarChart3 size={18} />} wide>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={chartData}>
                <CartesianGrid stroke="#e6ebef" vertical={false} />
                <XAxis dataKey="month" tickLine={false} axisLine={false} />
                <YAxis tickFormatter={compactMoney} tickLine={false} axisLine={false} width={48} />
                <Tooltip formatter={(value) => money(Number(value))} />
                <Bar dataKey="income" fill="#2f9e8f" radius={[4, 4, 0, 0]} />
                <Bar dataKey="expense" fill="#ef6f61" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Panel>

        <Panel title="Expenses by Category" icon={<Tags size={18} />}>
          <div className="donut-wrap">
            <ResponsiveContainer width="100%" height={232}>
              <PieChart>
                <Pie data={categoryExpenses} dataKey="totalAmount" nameKey="categoryName" innerRadius={58} outerRadius={88} paddingAngle={3}>
                  {categoryExpenses.map((_, index) => (
                    <Cell key={index} fill={categoryColors[index % categoryColors.length]} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => money(Number(value))} />
              </PieChart>
            </ResponsiveContainer>
            <div className="legend-list">
              {categoryExpenses.slice(0, 5).map((item, index) => (
                <span key={item.categoryName}>
                  <i style={{ background: categoryColors[index % categoryColors.length] }} />
                  {item.categoryName}
                </span>
              ))}
            </div>
          </div>
        </Panel>
      </section>

      <section className="content-grid">
        <Panel title="Recent Transactions" icon={<ListChecks size={18} />} wide>
          <TransactionTable transactions={transactions.slice(0, 8)} />
        </Panel>
        <Panel title="Budget Status" icon={<Gauge size={18} />}>
          <div className="budget-list compact">
            {budgetChecks.slice(0, 5).map((budget) => (
              <ProgressRow key={budget.budgetId} label={budget.categoryName} value={budget.spent} limit={budget.budgetLimit} status={budget.status} />
            ))}
          </div>
        </Panel>
      </section>
    </div>
  )
}

function Metric({ icon, label, value, tone }: { icon: ReactNode; label: string; value: number; tone: string }) {
  return (
    <div className={`metric ${tone}`}>
      <div className="metric-icon">{icon}</div>
      <span>{label}</span>
      <strong>{money(value)}</strong>
    </div>
  )
}

function TransactionTable({ transactions }: { transactions: Transaction[] }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Date</th>
            <th>Description</th>
            <th>Category</th>
            <th>Type</th>
            <th>Amount</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map((transaction) => (
            <tr key={transaction.id}>
              <td>{transaction.transactionDate}</td>
              <td>{transaction.description}</td>
              <td>{transaction.categoryName}</td>
              <td><span className={`type-pill ${transaction.type.toLowerCase()}`}>{transaction.type}</span></td>
              <td className={transaction.type === 'INCOME' ? 'amount income-text' : 'amount expense-text'}>
                {transaction.type === 'INCOME' ? '+' : '-'}{money(transaction.amount)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function ProgressRow({ label, value, limit, status }: { label: string; value: number; limit: number; status: 'OK' | 'EXCEEDED' }) {
  const percent = Math.min((value / limit) * 100, 100)

  return (
    <div className="progress-row">
      <div>
        <strong>{label}</strong>
        <span>{money(value)} / {money(limit)}</span>
      </div>
      <div className="progress-track">
        <i className={status === 'EXCEEDED' ? 'danger' : ''} style={{ width: `${percent}%` }} />
      </div>
    </div>
  )
}

function GoalCard({ goal }: { goal: SavingGoal }) {
  return (
    <article className="goal-card">
      <div className="goal-top">
        <strong>{goal.name}</strong>
        <span>{Number(goal.progressPercentage).toFixed(1)}%</span>
      </div>
      <div className="progress-track">
        <i style={{ width: `${Math.min(goal.progressPercentage, 100)}%` }} />
      </div>
      <small>{money(goal.currentAmount)} saved of {money(goal.targetAmount)}</small>
    </article>
  )
}

export default App
