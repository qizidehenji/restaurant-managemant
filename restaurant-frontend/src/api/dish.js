import request from './request'

export function getDishList() {
  return request({ url: '/dish/list', method: 'get' })
}

// 新增：获取菜品分类列表
export function getCategoryList() {
  return request({ url: '/category/list', method: 'get' })
}

export function addDish(dishData, file) {
  const formData = new FormData()

  // 直接传递各个字段,包括必填的status
  formData.append('dishName', dishData.dishName)
  formData.append('price', dishData.price)
  formData.append('categoryId', dishData.categoryId)
  formData.append('status', dishData.status || 1)  // 默认状态为1(上架)

  // 图片文件(必填)
  if (file) {
    formData.append('file', file)
  }

  console.log('新增菜品 - FormData字段:', {
    dishName: dishData.dishName,
    price: dishData.price,
    categoryId: dishData.categoryId,
    status: dishData.status || 1,
    hasFile: !!file
  })

  return request({
    url: '/dish/add',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function updateDish(dishData, file) {
  const formData = new FormData()

  // 根据后端Dish实体类,直接传递各个字段
  formData.append('id', dishData.id)
  formData.append('dishName', dishData.dishName)
  formData.append('price', dishData.price)
  formData.append('categoryId', dishData.categoryId)

  // 图片文件(可选)
  if (file) {
    formData.append('file', file)
  }

  console.log('更新菜品 - FormData字段:', {
    id: dishData.id,
    dishName: dishData.dishName,
    price: dishData.price,
    categoryId: dishData.categoryId,
    managerId: dishData.managerId || 1,
    hasFile: !!file
  })

  return request({
    url: '/dish/update',
    method: 'put',
    params: {
      managerId: dishData.managerId || 1
    },
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function deleteDish(id) {
  return request({ url: `/dish/delete/${id}`, method: 'delete' })
}
