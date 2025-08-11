import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { CreditCard, Users, DollarSign, Calendar, User, CheckCircle, XCircle } from 'lucide-react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';

interface Expense {
  id: number;
  title: string;
  description: string;
  totalAmount: number;
  paidBy: {
    id: number;
    firstName: string;
    lastName: string;
  };
  group: {
    id: number;
    name: string;
  };
  expenseDate: string;
  createdAt: string;
  items: ExpenseItem[];
  shares: ExpenseShare[];
}

interface ExpenseItem {
  id: number;
  name: string;
  price: number;
  quantity: number;
  totalPrice: number;
}

interface ExpenseShare {
  id: number;
  user: {
    id: number;
    firstName: string;
    lastName: string;
  };
  amount: number;
  isPaid: boolean;
  paidAt?: string;
}

const Expenses: React.FC = () => {
  const { user } = useAuth();
  const [expenses, setExpenses] = useState<Expense[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [selectedGroup, setSelectedGroup] = useState<number | 0>(0);
  const [groups, setGroups] = useState<{ id: number; name: string }[]>([]);

  useEffect(() => {
    fetchGroups();
  }, []);

  useEffect(() => {
    if (selectedGroup > 0) {
      fetchExpenses(selectedGroup);
    }
  }, [selectedGroup]);

  const fetchGroups = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch('/groups', {
        headers: {
          'Authorization': token || '',
        },
      });
      
      if (response.ok) {
        const data = await response.json();
        setGroups(data.groups || []);
        if (data.groups && data.groups.length > 0) {
          setSelectedGroup(data.groups[0].id);
        }
      }
    } catch (error) {
      console.error('Error fetching groups:', error);
    }
  };

  const fetchExpenses = async (groupId: number) => {
    try {
      setIsLoading(true);
      const token = localStorage.getItem('token');
      const response = await fetch(`/bills/group/${groupId}`, {
        headers: {
          'Authorization': token || '',
        },
      });
      
      if (response.ok) {
        const data = await response.json();
        setExpenses(data || []);
      }
    } catch (error) {
      console.error('Error fetching expenses:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const markShareAsPaid = async (expenseId: number, userId: number) => {
    try {
      const token = localStorage.getItem('token');
      const response = await fetch(`/bills/${expenseId}/mark-paid`, {
        method: 'POST',
        headers: {
          'Authorization': token || '',
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ userId }),
      });

      if (response.ok) {
        toast.success('Payment marked as received!');
        // Refresh expenses
        if (selectedGroup > 0) {
          fetchExpenses(selectedGroup);
        }
      } else {
        const data = await response.json();
        toast.error(data.error || 'Failed to mark payment');
      }
    } catch (error) {
      toast.error('Network error. Please try again.');
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    });
  };

  const getTotalOwed = (expense: Expense) => {
    const userShare = expense.shares.find(share => share.user.id === user?.id);
    return userShare ? userShare.amount : 0;
  };

  const getTotalOwedToUser = (expense: Expense) => {
    if (expense.paidBy.id === user?.id) {
      const totalPaid = expense.totalAmount;
      const totalCollected = expense.shares
        .filter(share => share.isPaid)
        .reduce((sum, share) => sum + share.amount, 0);
      return totalPaid - totalCollected;
    }
    return 0;
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Expenses</h1>
        <p className="mt-2 text-gray-600">
          View and manage all expenses across your groups.
        </p>
      </div>

      {/* Group Filter */}
      <div className="mb-6">
        <label className="block text-sm font-medium text-gray-700 mb-2">
          Filter by Group
        </label>
        <select
          value={selectedGroup}
          onChange={(e) => setSelectedGroup(Number(e.target.value))}
          className="px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        >
          <option value={0}>All Groups</option>
          {groups.map((group) => (
            <option key={group.id} value={group.id}>
              {group.name}
            </option>
          ))}
        </select>
      </div>

      {/* Expenses List */}
      <div className="space-y-6">
        {expenses.map((expense) => (
          <div key={expense.id} className="bg-white rounded-lg shadow-md p-6">
            <div className="flex justify-between items-start mb-4">
              <div>
                <h3 className="text-xl font-semibold text-gray-900">{expense.title}</h3>
                {expense.description && (
                  <p className="text-gray-600 mt-1">{expense.description}</p>
                )}
                <div className="flex items-center space-x-4 mt-2 text-sm text-gray-500">
                  <span className="flex items-center space-x-1">
                    <Users className="h-4 w-4" />
                    <span>{expense.group.name}</span>
                  </span>
                  <span className="flex items-center space-x-1">
                    <Calendar className="h-4 w-4" />
                    <span>{formatDate(expense.expenseDate)}</span>
                  </span>
                </div>
              </div>
              <div className="text-right">
                <div className="text-2xl font-bold text-gray-900">
                  ${expense.totalAmount}
                </div>
                <div className="text-sm text-gray-500">
                  Paid by {expense.paidBy.firstName} {expense.paidBy.lastName}
                </div>
              </div>
            </div>

            {/* Items */}
            {expense.items && expense.items.length > 0 && (
              <div className="mb-4">
                <h4 className="text-sm font-medium text-gray-700 mb-2">Items:</h4>
                <div className="space-y-1">
                  {expense.items.map((item) => (
                    <div key={item.id} className="flex justify-between text-sm">
                      <span className="text-gray-600">
                        {item.name} × {item.quantity}
                      </span>
                      <span className="text-gray-900">${item.totalPrice}</span>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Expense Shares */}
            <div className="border-t pt-4">
              <h4 className="text-sm font-medium text-gray-700 mb-3">Split Details:</h4>
              <div className="space-y-2">
                {expense.shares.map((share) => (
                  <div key={share.id} className="flex items-center justify-between p-2 bg-gray-50 rounded-lg">
                    <div className="flex items-center space-x-2">
                      <User className="h-4 w-4 text-gray-400" />
                      <span className="text-sm font-medium text-gray-900">
                        {share.user.firstName} {share.user.lastName}
                      </span>
                      {share.user.id === user?.id && (
                        <span className="text-xs bg-blue-100 text-blue-800 px-2 py-1 rounded-full">
                          You
                        </span>
                      )}
                    </div>
                    <div className="flex items-center space-x-3">
                      <span className="text-sm font-medium text-gray-900">
                        ${share.amount}
                      </span>
                      {share.isPaid ? (
                        <span className="flex items-center space-x-1 text-green-600">
                          <CheckCircle className="h-4 w-4" />
                          <span className="text-xs">Paid</span>
                        </span>
                      ) : (
                        <span className="flex items-center space-x-1 text-red-600">
                          <XCircle className="h-4 w-4" />
                          <span className="text-xs">Unpaid</span>
                        </span>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Action Buttons */}
            <div className="flex justify-between items-center mt-4 pt-4 border-t">
              <div className="text-sm text-gray-600">
                {expense.paidBy.id === user?.id ? (
                  <span>
                    You're owed: <span className="font-medium text-green-600">
                      ${getTotalOwedToUser(expense).toFixed(2)}
                    </span>
                  </span>
                ) : (
                  <span>
                    You owe: <span className="font-medium text-red-600">
                      ${getTotalOwed(expense).toFixed(2)}
                    </span>
                  </span>
                )}
              </div>
              
              {expense.paidBy.id !== user?.id && (
                <button
                  onClick={() => markShareAsPaid(expense.id, user?.id || 0)}
                  className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md text-sm font-medium transition-colors"
                >
                  Mark as Paid
                </button>
              )}
            </div>
          </div>
        ))}
      </div>

      {expenses.length === 0 && (
        <div className="text-center py-12">
          <CreditCard className="mx-auto h-12 w-12 text-gray-400 mb-4" />
          <h3 className="text-lg font-medium text-gray-900 mb-2">No expenses yet</h3>
          <p className="text-gray-500 mb-6">
            {selectedGroup === 0 
              ? "Create a group and add some expenses to get started."
              : "This group doesn't have any expenses yet."
            }
          </p>
          <Link
            to="/upload"
            className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-md font-medium transition-colors"
          >
            Upload First Bill
          </Link>
        </div>
      )}
    </div>
  );
};

export default Expenses;
