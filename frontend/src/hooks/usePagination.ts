import { useMemo, useState } from 'react';

export const usePagination = <T,>(items: T[], pageSize = 8) => {
  const [page, setPage] = useState(1);
  const totalPages = Math.max(1, Math.ceil(items.length / pageSize));
  const currentPage = Math.min(page, totalPages);
  const pagedItems = useMemo(
    () => items.slice((currentPage - 1) * pageSize, currentPage * pageSize),
    [items, currentPage, pageSize]
  );
  return { pagedItems, currentPage, totalPages, totalItems: items.length, pageSize, setPage };
};
