import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { Upload, FileText, Users, DollarSign, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';

interface Group {
  id: number;
  name: string;
  description: string;
}

interface ExpenseItem {
  name: string;
  price: number;
  quantity: number;
  totalPrice: number;
}

const BillUpload: React.FC = () => {
  const { user } = useAuth();
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [groups, setGroups] = useState<Group[]>([]);
  const [selectedGroup, setSelectedGroup] = useState<number | 0>(0);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
  });
  const [isProcessing, setIsProcessing] = useState(false);
  const [ocrResult, setOcrResult] = useState<{
    totalAmount: number;
    items: ExpenseItem[];
    rawText: string;
  } | null>(null);

  useEffect(() => {
    fetchGroups();
  }, []);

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

  const handleFileSelect = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (file) {
      setSelectedFile(file);
      const url = URL.createObjectURL(file);
      setPreviewUrl(url);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!selectedFile || !selectedGroup) {
      toast.error('Please select a file and a group');
      return;
    }

    setIsProcessing(true);

    try {
      const formDataToSend = new FormData();
      formDataToSend.append('file', selectedFile);
      formDataToSend.append('groupId', selectedGroup.toString());
      formDataToSend.append('title', formData.title);
      formDataToSend.append('description', formData.description);
      formDataToSend.append('paidBy', user?.id.toString() || '');

      const token = localStorage.getItem('token');
      const response = await fetch('/bills/upload', {
        method: 'POST',
        headers: {
          'Authorization': token || '',
        },
        body: formDataToSend,
      });

      const data = await response.json();

      if (response.ok) {
        setOcrResult({
          totalAmount: data.totalAmount,
          items: data.items || [],
          rawText: data.ocrText || '',
        });
        toast.success('Bill processed successfully!');
      } else {
        toast.error(data.error || 'Failed to process bill');
      }
    } catch (error) {
      toast.error('Network error. Please try again.');
    } finally {
      setIsProcessing(false);
    }
  };

  const handleFormChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Upload Bill</h1>
        <p className="mt-2 text-gray-600">
          Upload a bill image and let our OCR technology extract the details automatically.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Upload Form */}
        <div className="bg-white rounded-lg shadow-md p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Bill Information</h2>
          
          <form onSubmit={handleSubmit} className="space-y-6">
            {/* File Upload */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Bill Image
              </label>
              <div className="border-2 border-dashed border-gray-300 rounded-lg p-6 text-center hover:border-gray-400 transition-colors">
                <input
                  type="file"
                  accept="image/*"
                  onChange={handleFileSelect}
                  className="hidden"
                  id="file-upload"
                />
                <label htmlFor="file-upload" className="cursor-pointer">
                  {previewUrl ? (
                    <div className="space-y-2">
                      <img
                        src={previewUrl}
                        alt="Preview"
                        className="mx-auto h-32 w-auto rounded-lg object-cover"
                      />
                      <p className="text-sm text-gray-600">Click to change image</p>
                    </div>
                  ) : (
                    <div className="space-y-2">
                      <Upload className="mx-auto h-12 w-12 text-gray-400" />
                      <p className="text-sm text-gray-600">
                        Click to upload or drag and drop
                      </p>
                      <p className="text-xs text-gray-500">PNG, JPG, JPEG up to 10MB</p>
                    </div>
                  )}
                </label>
              </div>
            </div>

            {/* Group Selection */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Group
              </label>
              <select
                value={selectedGroup}
                onChange={(e) => setSelectedGroup(Number(e.target.value))}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                required
              >
                <option value={0}>Select a group</option>
                {groups.map((group) => (
                  <option key={group.id} value={group.id}>
                    {group.name}
                  </option>
                ))}
              </select>
            </div>

            {/* Title */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Title
              </label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleFormChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                placeholder="e.g., Dinner at Restaurant"
                required
              />
            </div>

            {/* Description */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Description
              </label>
              <textarea
                name="description"
                value={formData.description}
                onChange={handleFormChange}
                rows={3}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                placeholder="Optional description of the expense"
              />
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={isProcessing || !selectedFile || !selectedGroup}
              className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white font-medium py-2 px-4 rounded-md transition-colors disabled:cursor-not-allowed"
            >
              {isProcessing ? (
                <span className="flex items-center justify-center">
                  <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                  Processing...
                </span>
              ) : (
                'Process Bill'
              )}
            </button>
          </form>
        </div>

        {/* OCR Results */}
        <div className="bg-white rounded-lg shadow-md p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">OCR Results</h2>
          
          {ocrResult ? (
            <div className="space-y-6">
              {/* Total Amount */}
              <div className="bg-green-50 p-4 rounded-lg">
                <div className="flex items-center space-x-2">
                  <DollarSign className="h-6 w-6 text-green-600" />
                  <span className="text-lg font-semibold text-green-900">
                    Total Amount: ${ocrResult.totalAmount}
                  </span>
                </div>
              </div>

              {/* Items */}
              {ocrResult.items && ocrResult.items.length > 0 && (
                <div>
                  <h3 className="text-lg font-medium text-gray-900 mb-3">Items Found</h3>
                  <div className="space-y-2">
                    {ocrResult.items.map((item, index) => (
                      <div key={index} className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                        <div>
                          <p className="font-medium text-gray-900">{item.name}</p>
                          <p className="text-sm text-gray-600">
                            Qty: {item.quantity} × ${item.price}
                          </p>
                        </div>
                        <span className="font-semibold text-gray-900">
                          ${item.totalPrice}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Raw OCR Text */}
              <div>
                <h3 className="text-lg font-medium text-gray-900 mb-3">Raw OCR Text</h3>
                <div className="bg-gray-50 p-3 rounded-lg">
                  <p className="text-sm text-gray-700 whitespace-pre-wrap">
                    {ocrResult.rawText}
                  </p>
                </div>
              </div>

              <div className="flex items-center space-x-2 text-green-600">
                <CheckCircle className="h-5 w-5" />
                <span className="text-sm font-medium">Bill processed successfully!</span>
              </div>
            </div>
          ) : (
            <div className="text-center py-12">
              <FileText className="mx-auto h-12 w-12 text-gray-400 mb-4" />
              <p className="text-gray-500">
                Upload a bill image to see OCR results here.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default BillUpload;
