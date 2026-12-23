import React from 'react';
import { SearchInput } from '../../common/SearchInput';
import { FilterTabs, type FilterTabOption } from '../../common/FilterTabs';

interface AdminTicketFilterBarProps {
  searchQuery: string;
  onSearchChange: (q: string) => void;
  activeStatus: string;
  onStatusChange: (id: string) => void;
  options: FilterTabOption[];
}

export const AdminTicketFilterBar: React.FC<AdminTicketFilterBarProps> = ({
  searchQuery,
  onSearchChange,
  activeStatus,
  onStatusChange,
  options,
}) => {
  return (
    <div className="flex flex-col sm:flex-row items-stretch sm:items-center justify-between gap-3 mb-5">
      <div className="w-full sm:w-80">
        <SearchInput
          value={searchQuery}
          onChange={onSearchChange}
          placeholder="Search by ticket #, client or issue..."
        />
      </div>
      <FilterTabs options={options} activeId={activeStatus} onSelect={onStatusChange} />
    </div>
  );
};
