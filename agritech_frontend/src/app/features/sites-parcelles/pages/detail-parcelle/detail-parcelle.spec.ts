import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailParcelle } from './detail-parcelle';

describe('DetailParcelle', () => {
  let component: DetailParcelle;
  let fixture: ComponentFixture<DetailParcelle>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DetailParcelle],
    }).compileComponents();

    fixture = TestBed.createComponent(DetailParcelle);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
