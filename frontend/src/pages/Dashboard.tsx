import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { CreditCard, Users, TrendingUp, Plus } from 'lucide-react';
import { Link } from 'react-router-dom';

interface Group {
  id: number;
  name: string;
  description: string;
  memberCount: number;
}

interface Expense {
  id: number;
  title: string;
  totalAmount: number;
  paidBy: string;
  createdAt: string;
}

const Dashboard: React.FC = () => {
  const { user } = useAuth();
  const [groups, setGroups] = useState<Group[]>([]);
  const [recentExpenses, setRecentExpenses] = useState<Expense[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const token = localStorage.getItem('token');
      
      // Fetch groups
      const groupsResponse = await fetch('/groups', {
        headers: {
          'Authorization': token || '',
        },
      });
      
      if (groupsResponse.ok) {
        const groupsData = await groupsResponse.json();
        setGroups(groupsData.groups || []);
      }
      
      // Fetch recent expenses (you might want to create a specific endpoint for this)
      // For now, we'll use a placeholder
      setRecentExpenses([
        {
          id: 1,
          title: "Dinner at Restaurant",
          totalAmount: 85.50,
          paidBy: "You",
          createdAt: "2024-01-15"
        }
      ]);
      
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
    } finally {
      setIsLoading(false);
    }
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div className="py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900">
            Welcome back, {user?.firstName}!
          </h1>
          <p className="mt-2 text-gray-600">
            Here's what's happening with your expenses and groups.
          </p>
        </div>

        {/* Quick Actions */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <Link
            to="/upload"
            className="bg-blue-600 hover:bg-blue-700 text-white p-6 rounded-lg shadow-md transition-colors"
          >
            <div className="flex items-center space-x-3">
              <Plus className="h-8 w-8" />
              <div>
                <h3 className="text-lg font-semibold">Upload Bill</h3>
                <p className="text-blue-100">Add a new expense</p>
              </div>
            </div>
          </Link>

          <Link
            to="/groups"
            className="bg-green-600 hover:bg-green-700 text-white p-6 rounded-lg shadow-md transition-colors"
          >
            <div className="flex items-center space-x-3">
              <Users className="h-8 w-8" />
              <div>
                <h3 className="text-lg font-semibold">Manage Groups</h3>
                <p className="text-green-100">View and edit groups</p>
              </div>
            </div>
          </Link>

          <Link
            to="/expenses"
            className="bg-purple-600 hover:bg-purple-700 text-white p-6 rounded-lg shadow-md transition-colors"
          >
            <div className="flex items-center space-x-3">
              <CreditCard className="h-8 w-8" />
              <div>
                <h3 className="text-lg font-semibold">View Expenses</h3>
                <p className="text-purple-100">See all expenses</p>
              </div>
            </div>
          </Link>
        </div>

        {/* Stats Overview */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-white p-6 rounded-lg shadow-md">
            <div className="flex items-center">
              <div className="p-2 bg-blue-100 rounded-lg">
                <Users className="h-6 w-6 text-blue-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Total Groups</p>
                <p className="text-2xl font-semibold text-gray-900">{groups.length}</p>
              </div>
            </div>
          </div>

          <div className="bg-white p-6 rounded-lg shadow-md">
            <div className="flex items-center">
              <div className="p-2 bg-green-100 rounded-lg">
                <CreditCard className="h-6 w-6 text-green-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Total Expenses</p>
                <p className="text-2xl font-semibold text-gray-900">{recentExpenses.length}</p>
              </div>
            </div>
          </div>

          <div className="bg-white p-6 rounded-lg shadow-md">
            <div className="flex items-center">
              <div className="p-2 bg-purple-100 rounded-lg">
                <TrendingUp className="h-6 w-6 text-purple-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">This Month</p>
                <p className="text-2xl font-semibold text-gray-900">$0</p>
              </div>
            </div>
          </div>
        </div>

        {/* Recent Activity */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Recent Groups */}
          <div className="bg-white rounded-lg shadow-md">
            <div className="p-6 border-b border-gray-200">
              <h3 className="text-lg font-semibold text-gray-900">Your Groups</h3>
            </div>
            <div className="p-6">
              {groups.length === 0 ? (
                <p className="text-gray-500 text-center py-8">
                  You haven't joined any groups yet.
                  <Link to="/groups" className="text-blue-600 hover:text-blue-500 ml-1">
                    Create one now!
                  </Link>
                </p>
              ) : (
                <div className="space-y-4">
                  {groups.slice(0, 5).map((group) => (
                    <div key={group.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                      <div>
                        <h4 className="font-medium text-gray-900">{group.name}</h4>
                        <p className="text-sm text-gray-600">{group.description}</p>
                      </div>
                      <span className="text-sm text-gray-500">{group.memberCount} members</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* Recent Expenses */}
          <div className="bg-white rounded-lg shadow-md">
            <div className="p-6 border-b border-gray-200">
              <h3 className="text-lg font-semibold text-gray-900">Recent Expenses</h3>
            </div>
            <div className="p-6">
              {recentExpenses.length === 0 ? (
                <p className="text-gray-500 text-center py-8">
                  No expenses yet.
                  <Link to="/upload" className="text-blue-600 hover:text-blue-500 ml-1">
                    Upload your first bill!
                  </Link>
                </p>
              ) : (
                <div className="space-y-4">
                  {recentExpenses.map((expense) => (
                    <div key={expense.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                      <div>
                        <h4 className="font-medium text-gray-900">{expense.title}</h4>
                        <p className="text-sm text-gray-600">Paid by {expense.paidBy}</p>
                      </div>
                      <div className="text-right">
                        <p className="font-medium text-gray-900">${expense.totalAmount}</p>
                        <p className="text-sm text-gray-500">{expense.createdAt}</p>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
