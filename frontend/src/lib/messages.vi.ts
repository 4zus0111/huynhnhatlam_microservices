import { isApiError } from "@/lib/api-error"

/** All end-user text is Vietnamese and lives here (no i18n library). */
export const messages = {
  appName: "Quản lý nhà trọ",
  common: {
    loading: "Đang tải...",
    retry: "Thử lại",
    cancel: "Hủy",
    confirm: "Xác nhận",
    save: "Lưu",
    delete: "Xóa",
    logout: "Đăng xuất",
    empty: "Chưa có dữ liệu",
    loadError: "Không thể tải dữ liệu",
  },
  nav: {
    dashboard: "Tổng quan",
    properties: "Nhà trọ",
    rooms: "Phòng",
    tenants: "Khách thuê",
    contracts: "Hợp đồng",
    meterReadings: "Chỉ số điện nước",
    invoices: "Hóa đơn",
    incidents: "Sự cố",
    reports: "Báo cáo",
    notifications: "Thông báo",
    settings: "Cài đặt",
    home: "Trang chủ",
    profile: "Cá nhân",
  },
  contracts: {
    description: "Tạo hợp đồng, kích hoạt (phòng chuyển sang Đang thuê) và chấm dứt (phòng được trả lại).",
    listTitle: "Danh sách hợp đồng",
    createTitle: "Tạo hợp đồng nháp",
    columns: { no: "Số HĐ", room: "Phòng", tenant: "Khách thuê", period: "Thời hạn", rent: "Tiền thuê", status: "Trạng thái" },
    status: { draft: "Nháp", active: "Hiệu lực", expired: "Hết hạn", terminated: "Đã chấm dứt" },
    fields: {
      property: "Nhà trọ",
      room: "Phòng",
      tenant: "Khách thuê",
      startDate: "Ngày bắt đầu",
      endDate: "Ngày kết thúc",
      monthlyRent: "Tiền thuê/tháng",
      depositAmount: "Tiền cọc",
      electric: "Chỉ số điện đầu",
      water: "Chỉ số nước đầu",
    },
    select: "-- Chọn --",
    create: "Tạo hợp đồng",
    created: "Đã tạo hợp đồng",
    activate: "Kích hoạt",
    activated: "Đã kích hoạt hợp đồng",
    activateConfirm: "Phòng sẽ chuyển sang trạng thái Đang thuê. Tiếp tục?",
    terminate: "Chấm dứt",
    terminated: "Đã chấm dứt hợp đồng",
    terminateConfirm: "Hợp đồng sẽ bị chấm dứt và phòng được trả về Còn trống. Tiếp tục?",
  },
  properties: {
    description: "Danh sách nhà trọ, phòng và kiểm tra tình trạng phòng qua Rental Service.",
    listTitle: "Nhà trọ",
    roomsTitle: "Danh sách phòng",
    selectProperty: "Chọn một nhà trọ để xem danh sách phòng",
    columns: { code: "Mã phòng", floor: "Tầng", price: "Giá thuê", status: "Trạng thái" },
    status: { available: "Còn trống", occupied: "Đang thuê", maintenance: "Bảo trì" },
    availability: {
      button: "Kiểm tra qua Rental",
      result: (room: string, property: string, available: boolean) =>
        available
          ? `Phòng ${room} (${property}) còn trống, có thể tạo hợp đồng mới.`
          : `Phòng ${room} (${property}) hiện không thể tạo hợp đồng mới.`,
    },
  },
} as const

/** Backend `error.code` -> Vietnamese text. */
export const errorMessages: Record<string, string> = {
  VALIDATION_ERROR: "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.",
  UNAUTHENTICATED: "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.",
  ACCESS_DENIED: "Bạn không có quyền thực hiện thao tác này.",
  RESOURCE_NOT_FOUND: "Không tìm thấy dữ liệu yêu cầu.",
  METHOD_NOT_ALLOWED: "Thao tác không được hỗ trợ.",
  CONFLICT: "Thao tác xung đột với trạng thái hiện tại.",
  UNSUPPORTED_MEDIA_TYPE: "Định dạng dữ liệu không được hỗ trợ.",
  INTERNAL_ERROR: "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
  DOWNSTREAM_UNAVAILABLE: "Dịch vụ tạm thời không khả dụng. Vui lòng thử lại sau.",
  NETWORK_ERROR: "Không thể kết nối tới máy chủ.",
  AUTH_INVALID_CREDENTIALS: "Email hoặc mật khẩu không đúng.",
  AUTH_ACCOUNT_NOT_FOUND: "Không tìm thấy tài khoản với email này.",
  AUTH_PROVIDER_DISABLED: "Phương thức đăng nhập này chưa được bật.",
  PROPERTY_NOT_FOUND: "Không tìm thấy nhà trọ.",
  ROOM_NOT_FOUND: "Không tìm thấy phòng.",
  PROPERTY_CODE_DUPLICATED: "Mã nhà trọ đã tồn tại.",
  PROPERTY_HAS_OCCUPIED_ROOMS: "Nhà trọ còn phòng đang thuê nên không thể xóa.",
  ROOM_CODE_DUPLICATED: "Mã phòng đã tồn tại trong nhà trọ này.",
  ROOM_STATUS_LOCKED: "Trạng thái phòng do hợp đồng quyết định, chỉ chuyển được giữa Còn trống và Bảo trì.",
  ROOM_OCCUPIED: "Phòng đang được thuê nên không thể xóa.",
  AMENITY_NOT_FOUND: "Không tìm thấy tiện ích.",
  AMENITY_NAME_DUPLICATED: "Tên tiện ích đã tồn tại.",
  AMENITY_IN_USE: "Tiện ích đang được dùng bởi phòng nên không thể xóa.",
  TENANT_NOT_FOUND: "Không tìm thấy khách thuê.",
  TENANT_ID_NUMBER_DUPLICATED: "Số CCCD/CMND đã tồn tại.",
  TENANT_HAS_OPEN_CONTRACT: "Khách thuê còn hợp đồng nháp hoặc đang hiệu lực nên không thể xóa.",
  CONTRACT_NOT_FOUND: "Không tìm thấy hợp đồng.",
  CONTRACT_NOT_EDITABLE: "Chỉ sửa được hợp đồng ở trạng thái nháp.",
  CONTRACT_INVALID_PERIOD: "Ngày kết thúc phải sau ngày bắt đầu.",
  DOWNSTREAM_ERROR: "Dịch vụ phụ thuộc trả về lỗi không mong đợi.",
  CONTRACT_INVALID_STATE: "Hợp đồng không ở trạng thái phù hợp để thực hiện thao tác này.",
  ROOM_STATUS_CONFLICT: "Trạng thái phòng đã thay đổi, vui lòng tải lại.",
  ROOM_NOT_AVAILABLE: "Phòng hiện không thể tạo hợp đồng mới.",
  CONTRACT_OVERLAP: "Thời gian hợp đồng bị trùng với hợp đồng khác của phòng.",
  METER_READING_DECREASING: "Chỉ số mới không được nhỏ hơn chỉ số cũ.",
  INVOICE_ALREADY_PAID: "Hóa đơn đã được thanh toán.",
  PAYMENT_EXCEEDS_BALANCE: "Số tiền thanh toán vượt quá số dư còn lại.",
}

export function getErrorMessage(error: unknown): string {
  if (isApiError(error)) {
    return errorMessages[error.code] ?? errorMessages.INTERNAL_ERROR
  }
  return errorMessages.INTERNAL_ERROR
}
